<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';

$errors = [];
$saved = false;
$source = $_SERVER['REQUEST_METHOD'] === 'POST' ? $_POST : $_GET;
$auto = [];
foreach (AUTO as $key => $max) {
    $auto[$key] = clip($source[$key] ?? '', $max);
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $age = token_age($_POST['token'] ?? null);
    if (($_POST['website'] ?? '') !== '' || $age === null || $age < 3 || $age > 86400) {
        $errors[] = 'Formularul a expirat. Reîncarcă pagina și trimite din nou.';
    } else {
        try {
            if (rate_limited()) {
                $errors[] = 'Ai trimis deja mai multe răspunsuri. Încearcă din nou peste câteva minute.';
            }
        } catch (PDOException $e) {
            error_log('feedback database unavailable: ' . $e->getMessage());
            $errors[] = 'Serverul nu poate salva acum răspunsurile. Te rugăm să încerci mai târziu.';
        }
    }
    $row = ['primit' => gmdate('c')] + $auto;
    foreach (DEVICE as $key => $label) {
        if ($auto[$key] === '') {
            $errors[] = 'Completează: ' . $label;
        }
    }
    foreach (CHOICES as $key => $choice) {
        $value = (string) ($_POST[$key] ?? '');
        if (!in_array($value, array_map('strval', array_keys($choice['options'])), true)) {
            $errors[] = 'Răspunde la: ' . $choice['label'];
        }
        $row[$key] = $value;
    }
    foreach (array_merge(array_keys(RATINGS), ['dificultate']) as $key) {
        $value = (string) ($_POST[$key] ?? '');
        if (!in_array($value, ['1', '2', '3', '4', '5'], true)) {
            $errors[] = 'Alege o notă pentru: ' . (RATINGS[$key] ?? 'Dificultate');
        }
        $row[$key] = $value;
    }
    foreach (TEXTS as $key => $label) {
        $row[$key] = clip($_POST[$key] ?? '', TEXT_MAX);
    }
    if (!$errors) {
        $saved = store_response($row);
        if (!$saved) {
            $errors[] = 'Răspunsul nu a putut fi salvat. Te rugăm să încerci mai târziu.';
        }
    }
}

function scale(string $name, ?string $current, array $labels = []): string
{
    $html = '<div class="scale" role="radiogroup">';
    for ($i = 1; $i <= 5; $i++) {
        $checked = $current === (string) $i ? ' checked' : '';
        $text = $labels[(string) $i] ?? (string) $i;
        $html .= '<label><input type="radio" name="' . h($name) . '" value="' . $i . '"' . $checked . ' required><span>' . h($text) . '</span></label>';
    }
    return $html . '</div>';
}

function device_select(string $name, array $options, string $current): string
{
    $options[] = UNKNOWN;
    if ($current !== '' && !in_array($current, $options, true)) {
        array_unshift($options, $current);
    }
    $html = '<select id="' . h($name) . '" name="' . h($name) . '" required><option value="">Alege…</option>';
    foreach ($options as $option) {
        $html .= '<option value="' . h($option) . '"' . ($option === $current ? ' selected' : '') . '>' . h($option) . '</option>';
    }
    return $html . '</select>';
}

$fromGame = $_SERVER['REQUEST_METHOD'] !== 'POST' && array_filter(array_intersect_key($auto, DEVICE)) !== [];
?><!DOCTYPE html>
<html lang="ro">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Feedback — Streets of Sibiu</title>
<link rel="stylesheet" href="style.css?v=3">
</head>
<body>
<header class="topbar"><a class="name" href="index.php">Streets of Sibiu</a><nav><a href="leaderboard.php">Clasament</a></nav></header>
<main>
<h1>Cum a fost?</h1>
<?php if ($saved): ?>
<div class="card notice"><strong>Mulțumim!</strong><p>Răspunsul tău a fost salvat. Ne ajută direct la versiunea finală.</p></div>
<p><a href="index.php">Înapoi la pagina jocului</a></p>
<?php else: ?>
<p>Durează 2–3 minute. Notele merg de la 1 (foarte slab) la 5 (foarte bun). Nu cerem și nu salvăm date personale.</p>
<?php if ($errors): ?>
<div class="card error"><?php foreach (array_unique($errors) as $error): ?><p><?= h($error) ?></p><?php endforeach; ?></div>
<?php endif; ?>
<form method="post" action="feedback.php">
<input type="hidden" name="token" value="<?= h(form_token()) ?>">
<div class="trap" aria-hidden="true"><label>Website <input type="text" name="website" tabindex="-1" autocomplete="off"></label></div>
<input type="hidden" name="eroare" value="<?= h($auto['eroare']) ?>">
<?php if ($fromGame): ?>
<p class="auto">Datele despre joc și telefon au fost completate automat din joc.</p>
<?php endif; ?>
<?php if ($auto['eroare'] !== ''): ?>
<p class="auto">Răspunsul include raportul ultimei închideri neașteptate.</p>
<?php endif; ?>

<label for="versiune"><?= h(DEVICE['versiune']) ?></label>
<?= device_select('versiune', game_versions(), $auto['versiune']) ?>

<label for="telefon"><?= h(DEVICE['telefon']) ?> <span class="hint">(îl găsești în Setări → Despre telefon; dacă nu îl știi, scrie marca)</span></label>
<input id="telefon" type="text" name="telefon" list="marci" maxlength="<?= AUTO['telefon'] ?>" placeholder="de ex. Samsung Galaxy A54" value="<?= h($auto['telefon']) ?>" autocomplete="off" required>
<datalist id="marci">
<?php foreach (PHONE_BRANDS as $brand): ?>
<option value="<?= h($brand) ?>"></option>
<?php endforeach; ?>
</datalist>

<label for="android"><?= h(DEVICE['android']) ?></label>
<?= device_select('android', android_versions(), $auto['android']) ?>

<?php foreach (['timp', 'nivel'] as $key): ?>
<label for="<?= h($key) ?>"><?= h(CHOICES[$key]['label']) ?></label>
<select id="<?= h($key) ?>" name="<?= h($key) ?>" required>
<option value="">Alege…</option>
<?php foreach (CHOICES[$key]['options'] as $value => $text): ?>
<option value="<?= h($value) ?>"<?= ($source[$key] ?? '') === (string) $value ? ' selected' : '' ?>><?= h($text) ?></option>
<?php endforeach; ?>
</select>
<?php endforeach; ?>

<?php foreach (RATINGS as $key => $label): ?>
<label><?= h($label) ?></label>
<?= scale($key, $source[$key] ?? null) ?>
<?php endforeach; ?>

<label>Dificultatea <span class="hint">(3 = potrivită)</span></label>
<?= scale('dificultate', $source['dificultate'] ?? null, DIFFICULTY) ?>

<?php foreach (['cadere', 'recomanda'] as $key): ?>
<label for="<?= h($key) ?>"><?= h(CHOICES[$key]['label']) ?></label>
<select id="<?= h($key) ?>" name="<?= h($key) ?>" required>
<option value="">Alege…</option>
<?php foreach (CHOICES[$key]['options'] as $value => $text): ?>
<option value="<?= h($value) ?>"<?= ($source[$key] ?? '') === (string) $value ? ' selected' : '' ?>><?= h($text) ?></option>
<?php endforeach; ?>
</select>
<?php endforeach; ?>

<?php foreach (TEXTS as $key => $label): ?>
<label for="<?= h($key) ?>"><?= h($label) ?> <span class="hint">(opțional)</span></label>
<textarea id="<?= h($key) ?>" name="<?= h($key) ?>" maxlength="<?= TEXT_MAX ?>"><?= h($source[$key] ?? '') ?></textarea>
<?php endforeach; ?>

<p><button class="button" type="submit">Trimite feedback-ul</button></p>
</form>
<?php endif; ?>
</main>
</body>
</html>
