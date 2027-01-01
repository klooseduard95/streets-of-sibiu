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
<p>Un roguelite cu vedere de sus pe străzile Sibiului: 8 niveluri, inamici, arme, upgrade-uri, un mini-boss la jumătatea drumului, un boss final și un mod fără sfârșit. Ne ajuți cu 15–30 de minute de joc și câteva minute de feedback.</p>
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
<li>Ai deja o versiune beta mai veche? Instaleaz-o pe cea nouă peste ea, fără să o dezinstalezi: recordul și partida salvată rămân.</li>
</ol>

<h2>Ce e nou</h2>
<h3>În 1.0-beta8</h3>
<ul>
<li><strong>Partidă salvată:</strong> jocul salvează la începutul fiecărui nivel, de la nivelul 2. Din meniu apeși <strong>Continue</strong> și reiei nivelul de la început.</li>
<li><strong>Ecran complet:</strong> fără benzi negre, iar camera ține personajul departe de degetele tale.</li>
<li><strong>Mișcare mai precisă:</strong> joystickul din stânga urmărește degetul și reacționează la mișcări mai mici.</li>
<li><strong>Poțiuni mai simple:</strong> atinge de două ori o poțiune din inventar ca să o folosești. Health Potion te vindecă acum până la viața maximă mărită prin upgrade-uri.</li>
<li><strong>Arme reechilibrate:</strong> drujba nu mai crește fără limită; Medium Rifle, SMG și Negev sunt mai puternice.</li>
</ul>
<h3>În 1.0-beta7</h3>
<ul>
<li><strong>Pigeon King:</strong> un mini-boss la nivelul 4.</li>
<li><strong>Mod fără sfârșit:</strong> după nivelul 8 alegi <strong>Keep going</strong> și continui cu inamici tot mai puternici.</li>
<li><strong>Inamici de elită</strong> (cu aură roșie sau aurie) și inamici care pot lăsa poțiuni.</li>
<li><strong>Abilități noi:</strong> gloanțe care străpung sau ricoșează, viață la fiecare inamic ucis, dash care rănește.</li>
<li><strong>Dash de la început:</strong> o accelerare scurtă, fără deblocare.</li>
<li><strong>Lovituri mai clare:</strong> numere de daune, lovituri critice, tremurat de ecran și vibrații (ultimele două se pot opri din Options).</li>
</ul>

<h2>Cum se joacă</h2>
<ul>
<li><strong>Stânga ecranului:</strong> trage cu degetul ca să mergi.</li>
<li><strong>Dreapta ecranului:</strong> al doilea joystick – împinge-l în direcția în care vrei să tragi; personajul trage cât timp îl ții împins. O atingere scurtă = un singur foc.</li>
<li><strong>Butoane:</strong> E (interacționezi, ieși din nivel), R (reîncarci), DASH (accelerare scurtă, disponibil de la început), PARRY (după ce îl deblochezi), pauză sus-dreapta.</li>
<li><strong>Harta mică</strong> din stânga sus arată camerele nivelului; cele vizitate sunt albastre.</li>
<li>Inventarul e în dreapta. Atinge un slot ca să-l alegi; atinge încă o dată o poțiune aleasă ca să o folosești; ține apăsat pe el ca să vezi ce face obiectul.</li>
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
