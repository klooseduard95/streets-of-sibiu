<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';

session_set_cookie_params(['httponly' => true, 'samesite' => 'Strict', 'secure' => !empty($_SERVER['HTTPS'])]);
session_start();

if (isset($_GET['logout'])) {
    $_SESSION = [];
    session_destroy();
    header('Location: results.php');
    exit;
}

$loginError = false;
$dbDown = false;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $limited = true;
    try {
        $limited = rate_limited();
    } catch (PDOException $e) {
        error_log('results database unavailable: ' . $e->getMessage());
        $dbDown = true;
    }
    if (!$limited && password_verify((string) ($_POST['password'] ?? ''), (string) config()['admin_password_hash'])) {
        session_regenerate_id(true);
        $_SESSION['admin'] = true;
        header('Location: results.php');
        exit;
    }
    $loginError = !$dbDown;
}

if (empty($_SESSION['admin'])) {
    ?><!DOCTYPE html>
<html lang="ro"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex"><title>Rezultate — autentificare</title><link rel="stylesheet" href="style.css?v=3"></head>
<body><main><h1>Rezultate feedback</h1>
<?php if ($loginError): ?><div class="card error"><p>Parolă greșită.</p></div><?php endif; ?>
<?php if ($dbDown): ?><div class="card error"><p>Baza de date nu răspunde. Verificați datele din config.php (db_dsn, db_user, db_pass).</p></div><?php endif; ?>
<form method="post"><label for="password">Parola</label><input id="password" type="password" name="password" autocomplete="current-password" required>
<p><button class="button" type="submit">Intră</button></p></form></main></body></html>
<?php
    exit;
}

try {
    $rows = load_responses();
    $crashRows = load_crashes();
} catch (PDOException $e) {
    error_log('results database unavailable: ' . $e->getMessage());
    http_response_code(503);
    exit('<!DOCTYPE html><html lang="ro"><meta charset="utf-8"><link rel="stylesheet" href="style.css?v=3"><main><h1>Rezultate feedback</h1><div class="card error"><p>Baza de date nu răspunde. Verificați datele din config.php (db_dsn, db_user, db_pass).</p></div></main></html>');
}
$columns = columns();

function cell(string $value): string
{
    if ($value !== '' && in_array($value[0], ['=', '+', '-', '@', "\t", "\r"], true)) {
        $value = "'" . $value;
    }
    return $value;
}

if (($_GET['format'] ?? '') === 'csv') {
    header('Content-Type: text/csv; charset=utf-8');
    header('Content-Disposition: attachment; filename="feedback-streets-of-sibiu.csv"');
    $out = fopen('php://output', 'w');
    fwrite($out, "\xEF\xBB\xBF");
    fputcsv($out, $columns, ',', '"', '');
    foreach ($rows as $row) {
        fputcsv($out, array_map(fn($c) => cell((string) ($row[$c] ?? '')), $columns), ',', '"', '');
    }
    exit;
}

if (($_GET['format'] ?? '') === 'json') {
    header('Content-Type: application/json; charset=utf-8');
    header('Content-Disposition: attachment; filename="feedback-streets-of-sibiu.json"');
    echo json_encode(['questions' => ['ratings' => RATINGS, 'difficulty' => DIFFICULTY, 'choices' => CHOICES, 'texts' => TEXTS], 'responses' => $rows, 'crashes' => $crashRows], JSON_UNESCAPED_UNICODE | JSON_PRETTY_PRINT);
    exit;
}

$averages = [];
foreach (array_merge(array_keys(RATINGS), ['dificultate']) as $key) {
    $values = array_map('intval', array_filter(array_column($rows, $key), fn($v) => $v !== ''));
    $averages[$key] = $values ? array_sum($values) / count($values) : null;
}
$crashes = count(array_filter($rows, fn($r) => ($r['cadere'] ?? 'nu') !== 'nu' || ($r['eroare'] ?? '') !== ''));
$phones = count(array_unique(array_filter(array_column($rows, 'telefon'))));
?><!DOCTYPE html>
<html lang="ro">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex">
<title>Rezultate feedback — Streets of Sibiu</title>
<link rel="stylesheet" href="style.css?v=3">
</head>
<body>
<main class="wide">
<h1>Rezultate feedback</h1>
<p><a href="?format=csv">Descarcă CSV</a> · <a href="?format=json">Descarcă JSON</a> · <a href="?logout=1">Ieșire</a></p>
<div class="row">
<div class="card"><div class="stat"><?= count($rows) ?></div>răspunsuri</div>
<div class="card"><div class="stat"><?= $phones ?></div>modele de telefon</div>
<div class="card"><div class="stat"><?= $crashes ?></div>închideri raportate în formular</div>
<div class="card"><div class="stat"><?= count($crashRows) ?></div>rapoarte automate de eroare</div>
</div>
<h2>Note medii (1–5)</h2>
<table>
<tr><th>Întrebare</th><th>Media</th></tr>
<?php foreach ($averages as $key => $avg): ?>
<tr><td><?= h(RATINGS[$key] ?? 'Dificultate (3 = potrivită)') ?></td><td><?= $avg === null ? '–' : number_format($avg, 2, ',', '') ?></td></tr>
<?php endforeach; ?>
</table>
<h2>Rapoarte automate de eroare</h2>
<?php if (!$crashRows): ?><p>Niciun raport.</p><?php else: ?>
<div class="scroll">
<table>
<tr><th>primit</th><th>versiune</th><th>telefon</th><th>android</th><th>eroare</th></tr>
<?php foreach (array_reverse($crashRows) as $crash): ?>
<tr><td><?= h($crash['primit']) ?></td><td><?= h($crash['versiune']) ?></td><td><?= h($crash['telefon']) ?></td><td><?= h($crash['android']) ?></td><td><pre style="white-space: pre-wrap; margin: 0"><?= h($crash['eroare']) ?></pre></td></tr>
<?php endforeach; ?>
</table>
</div>
<?php endif; ?>
<h2>Toate răspunsurile</h2>
<div class="scroll">
<table>
<tr><?php foreach ($columns as $c): ?><th><?= h($c) ?></th><?php endforeach; ?></tr>
<?php foreach (array_reverse($rows) as $row): ?>
<tr><?php foreach ($columns as $c): ?><td><?= nl2br(h((string) ($row[$c] ?? ''))) ?></td><?php endforeach; ?></tr>
<?php endforeach; ?>
</table>
</div>
</main>
</body>
</html>
