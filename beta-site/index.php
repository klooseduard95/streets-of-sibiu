<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';
$config = config();
$apk = $config['apk_file'];
$size = is_file(__DIR__ . '/' . $apk) ? round(filesize(__DIR__ . '/' . $apk) / 1048576, 1) . ' MB' : '';
?><!DOCTYPE html>
<html lang="ro">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Streets of Sibiu — versiunea beta</title>
<link rel="stylesheet" href="style.css">
</head>
<body>
<main>
<h1>Streets of Sibiu — testează versiunea beta</h1>
<p>Un roguelite cu vedere de sus pe străzile Sibiului: 8 niveluri, inamici, arme, upgrade-uri și un boss final. Ne ajuți cu 15–30 de minute de joc și câteva minute de feedback.</p>
<img class="hero" src="images/combat.png" alt="Captură din joc: personajul trage în hoți pe o stradă">

<div class="card">
<div class="row">
<div>
<a class="button" href="<?= h($apk) ?>" download>Descarcă jocul pentru Android</a>
<p>Versiunea <?= h($config['version']) ?><?= $size ? ' · ' . h($size) : '' ?> · Android 6 sau mai nou</p>
</div>
<?php if (is_file(__DIR__ . '/images/qr.png')): ?>
<img class="qr" src="images/qr.png" alt="Cod QR către această pagină">
<?php endif; ?>
</div>
</div>

<h2>Cum îl instalezi</h2>
<ol>
<li>Deschide pagina aceasta <strong>pe telefonul Android</strong> și apasă „Descarcă jocul”.</li>
<li>Deschide fișierul descărcat. Dacă telefonul întreabă, permite browserului să <strong>instaleze aplicații necunoscute</strong> (doar pentru acest fișier).</li>
<li>Dacă apare un avertisment Play Protect, alege <strong>„Instalează oricum”</strong>: aplicația nu vine din Play Store, de aceea Google nu o cunoaște.</li>
<li>Pornește <strong>Streets of Sibiu</strong> din lista de aplicații. Ține telefonul pe orizontală.</li>
</ol>

<h2>Cum se joacă</h2>
<ul>
<li><strong>Stânga ecranului:</strong> trage cu degetul ca să mergi.</li>
<li><strong>Dreapta ecranului:</strong> al doilea joystick – împinge-l în direcția în care vrei să tragi; personajul trage cât timp îl ții împins. O atingere scurtă = un singur foc.</li>
<li><strong>Butoane:</strong> E (interacționezi, ieși din nivel), R (reîncarci), DASH și PARRY (după ce le deblochezi), pauză sus-dreapta.</li>
<li>Atinge un slot din inventar ca să-l alegi; ține apăsat pe el ca să vezi ce face obiectul.</li>
</ul>

<h2>Clasament</h2>
<p>La finalul unei partide apasă <strong>Submit score</strong> și alege o poreclă. Nu folosi numele tău real: porecla și scorul sunt vizibile tuturor.</p>
<p><a class="button secondary" href="leaderboard.php">Vezi clasamentul</a></p>

<h2>Spune-ne cum a fost</h2>
<p>Cel mai simplu: butonul <strong>Feedback</strong> din meniul jocului (completează singur modelul telefonului). Sau direct aici:</p>
<p><a class="button secondary" href="feedback.php">Lasă feedback</a></p>

<footer>Proiect de facultate · versiune de test, nu e publicată în Play Store · formularul nu cere și nu salvează date personale. Dacă jocul se închide neașteptat, la următoarea pornire trimite automat un raport tehnic (versiunea jocului, modelul telefonului, versiunea de Android și primele rânduri ale erorii), fără date personale. Scorul se trimite doar dacă apeși „Submit score”: se salvează porecla aleasă, scorul, nivelul, inamicii uciși, timpul și versiunea jocului.</footer>
</main>
</body>
</html>
