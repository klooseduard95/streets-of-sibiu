<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';

$rows = null;
try {
    $rows = top_scores(SCORE_PAGE);
} catch (PDOException $e) {
    error_log('leaderboard database error: ' . $e->getMessage());
}
?><!DOCTYPE html>
<html lang="ro">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta http-equiv="refresh" content="30">
<title>Clasament — Streets of Sibiu</title>
<link rel="stylesheet" href="style.css?v=3">
</head>
<body>
<header class="topbar"><a class="name" href="index.php">Streets of Sibiu</a><nav><a href="feedback.php">Feedback</a></nav></header>
<main>
<h1>Clasament</h1>
<p>Cel mai bun scor al fiecărei porecle. Pagina se actualizează singură la 30 de secunde.</p>
<?php if ($rows === null): ?>
<div class="card error"><p>Clasamentul nu este disponibil acum. Încearcă mai târziu.</p></div>
<?php elseif (!$rows): ?>
<div class="card"><p>Încă nu există scoruri. Termină o partidă și apasă „Submit score”.</p></div>
<?php else: ?>
<div class="scroll">
<table>
<tr><th>Loc</th><th>Poreclă</th><th>Scor</th><th>Nivel</th><th>Timp</th></tr>
<?php foreach ($rows as $i => $row): ?>
<tr><td><?= $i + 1 ?></td><td><strong><?= h($row['name']) ?></strong></td><td><?= $row['points'] ?></td><td><?= $row['level'] > 8 ? 'Câștigat, apoi nivelul ' . $row['level'] : ($row['won'] ? 'Câștigat' : $row['level'] . '/8') ?></td><td><?= intdiv($row['seconds'], 60) . ':' . str_pad((string) ($row['seconds'] % 60), 2, '0', STR_PAD_LEFT) ?></td></tr>
<?php endforeach; ?>
</table>
</div>
<?php endif; ?>
<p><a href="index.php">Înapoi la pagina jocului</a></p>
</main>
</body>
</html>
