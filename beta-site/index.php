<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';
$config = config();
$apk = $config['apk_file'];
$size = is_file(__DIR__ . '/' . $apk) ? round(filesize(__DIR__ . '/' . $apk) / 1048576, 1) . ' MB' : '';
$top = [];
try {
    $top = top_scores(3);
} catch (Throwable $e) {
    error_log('start page leaderboard error: ' . $e->getMessage());
}
?><!DOCTYPE html>
<html lang="ro">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Streets of Sibiu — versiunea beta</title>
<meta name="description" content="Un roguelite pentru Android pe străzile Sibiului. Descarcă versiunea beta și spune-ne cum a fost.">
<meta name="theme-color" content="#3a2e47">
<meta property="og:title" content="Streets of Sibiu — versiunea beta">
<meta property="og:description" content="Un roguelite pentru Android pe străzile Sibiului. Descarcă și testează.">
<meta property="og:image" content="https://mobile.klooseduard.ro/images/share.jpg">
<link rel="icon" href="images/cone.png">
<link rel="preload" href="fonts/jersey-10-latin.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="style.css?v=3">
</head>
<body>
<header class="hero">
<div class="topbar"><nav><a href="leaderboard.php">Clasament</a><a href="feedback.php">Feedback</a></nav></div>
<div class="scene" role="img" aria-label="O stradă din joc, cu personajul, porumbei, o fantomă și șobolanul cu coroană"></div>
<div class="pitch">
<div>
<h1>Streets<br>of Sibiu</h1>
<p class="lead">Șobolani, hoți și porumbei au ocupat străzile Sibiului. Ai 8 niveluri, un pumn și ce arme găsești pe drum ca să ajungi la regele lor.</p>
<a class="button" href="<?= h($apk) ?>" download>Descarcă pentru Android</a>
<p class="meta">Versiunea <?= h($config['version']) ?><?= $size ? ', ' . h($size) : '' ?>. Gratuit, Android 6 sau mai nou.</p>
</div>
<?php if (is_file(__DIR__ . '/images/qr.png')): ?>
<p class="scan"><img class="qr" src="images/qr.png" alt="Cod QR către această pagină" width="168" height="168">Ești pe calculator? Scanează cu telefonul.</p>
<?php endif; ?>
</div>
</header>

<div class="chase" aria-hidden="true">
<div class="gang"><i class="sprite rat"></i><i class="sprite rat"></i><i class="sprite walker right criminal"></i><i class="sprite walker right thief"></i><i class="sprite walker right player"></i></div>
</div>

<main style="display: contents">
<section class="pavement" id="noutati">
<div class="wrap">
<h2>Ce e nou în beta9</h2>
<div class="news">
<article class="tile big">
<div><h3>King Rotta poate fi învins</h3><p>Globurile lui apar pe un cerc, se luminează roșu și abia apoi pornesc. Ai timp să te ferești.</p></div>
<img src="images/rotta-fight.webp" alt="King Rotta într-o intersecție, cu trei globuri înconjurate de lumină roșie în fața jucătorului" width="1100" height="495" loading="lazy">
</article>
<article class="tile half"><div class="icon"><i class="sprite still right player" style="background-position-y: -306px"></i></div><div><h3>Țintești mai ușor</h3><p>Ținta e verde și nu mai iese din ecran, iar joystickul din dreapta e mai stabil.</p></div></article>
<article class="tile half"><div class="icon"><img src="images/ghost.png" alt=""></div><div><h3>Fantomele contează</h3><p>Inamicii atinși de sferele lor lovesc cu 30% mai tare timp de 3 secunde. Îi recunoști după aura gri.</p></div></article>
<article class="tile half"><div class="icon"><img src="images/negev.png" alt=""></div><div><h3>Knife și Negev mai puternice</h3><p>Ambele arme lovesc mai tare.</p></div></article>
<article class="tile half"><div class="icon"><img src="images/potion.png" alt=""></div><div><h3>Înapoi la armă</h3><p>După ce folosești o poțiune, ai din nou în mână ultima armă.</p></div></article>
</div>
<div class="older">
<h3>Tot în beta9</h3>
<ul>
<li><strong>Volumele se păstrează</strong> după ce închizi jocul, iar glisoarele din Options sunt mai mari.</li>
<li><strong>Reload Parry și Medium Dash</strong> nu te mai lasă invulnerabil când ai o poțiune selectată.</li>
<li><strong>Cardul Charge Parry</strong> arată efectul real: daune x10 timp de 0,5 secunde.</li>
</ul>
</div>
<div class="older">
<h3>Din beta8</h3>
<ul>
<li><strong>Joc pe tot ecranul,</strong> fără benzi negre.</li>
<li><strong>Continui de unde ai rămas:</strong> jocul salvează la începutul fiecărui nivel, de la nivelul 2.</li>
<li><strong>Poțiuni din două atingeri:</strong> prima alege poțiunea, a doua o folosește.</li>
<li><strong>Joystickul din stânga</strong> urmărește degetul și simte și mișcările mici.</li>
<li><strong>Arme reechilibrate:</strong> Medium Rifle și SMG lovesc mai tare, iar drujba nu mai crește fără limită.</li>
</ul>
</div>
<div class="older">
<h3>Din beta7</h3>
<ul>
<li><strong>Mod fără sfârșit:</strong> după nivelul 8 alegi Keep going și continui.</li>
<li><strong>Inamici de elită,</strong> cu aură roșie sau aurie.</li>
<li><strong>Poțiuni de la inamici,</strong> nu doar din tomberoane.</li>
<li><strong>Abilități noi:</strong> gloanțe care străpung sau ricoșează, viață la fiecare inamic ucis, dash care rănește.</li>
<li><strong>Dash de la început,</strong> fără deblocare.</li>
<li><strong>Lovituri mai clare:</strong> numere de daune, tremurat de ecran și vibrații. Ultimele două se opresc din Options.</li>
</ul>
</div>
</div>
</section>

<section class="road">
<div class="wrap">
<h2>Cine te așteaptă pe stradă</h2>
<ul class="foes">
<li><div class="stand"><i class="sprite rat"></i></div><h3>Șobolanul</h3><p>Vine aproape și zgârie.</p></li>
<li><div class="stand"><img src="images/pigeon.png" alt="" width="111" height="114"></div><h3>Porumbelul</h3><p>Zboară spre tine din orice colț.</p></li>
<li><div class="stand"><i class="sprite still thief"></i></div><h3>Hoțul</h3><p>Cel cu aură aurie lasă mereu o poțiune.</p></li>
<li><div class="stand"><i class="sprite still criminal"></i></div><h3>Criminalul</h3><p>Aura roșie înseamnă că e mai rapid.</p></li>
<li><div class="stand"><img src="images/ghost.png" alt="" width="82" height="121"></div><h3>Fantoma</h3><p>Trimite sfere spre ceilalți inamici.</p></li>
<li><div class="stand"><img src="images/manhole.png" alt="" width="115" height="109"></div><h3>Canalul</h3><p>Scoate inamici noi până îl distrugi.</p></li>
<li><div class="stand"><span class="king"><img src="images/pigeon.png" alt="" width="148" height="152"><img class="crown" src="images/crown.png" alt=""></span></div><h3>Pigeon King</h3><p>Mini-boss la nivelul 4. Se înroșește înainte să plonjeze.</p></li>
<li><div class="stand"><img src="images/rotta.png" alt="" width="70" height="149"></div><h3>King Rotta</h3><p>Bossul final, la nivelul 8.</p></li>
</ul>
</div>
</section>

<section class="pavement" id="instalare">
<div class="wrap">
<h2>Cum îl instalezi</h2>
<ol class="install">
<li><span>Deschide pagina aceasta <strong>pe telefon</strong> și apasă butonul de descărcare.</span></li>
<li><span>Deschide fișierul. Dacă telefonul întreabă, permite browserului să <strong>instaleze aplicații necunoscute</strong>.</span></li>
<li><span>La avertismentul Play Protect alege <strong>„Instalează oricum”</strong>. Apare pentru că jocul nu vine din Play Store.</span></li>
<li><span>Pornește <strong>Streets of Sibiu</strong> și ține telefonul pe orizontală.</span></li>
</ol>
<p><strong>Ai deja o versiune beta?</strong> Instaleaz-o pe cea nouă peste ea, fără să o dezinstalezi. Recordul și partida salvată rămân.</p>
<a class="button" href="<?= h($apk) ?>" download>Descarcă <?= h($config['version']) ?></a>
</div>
</section>

<section class="road">
<div class="wrap play">
<div class="pad">
<img class="screen" src="images/play.webp" alt="Ecranul jocului, cu comenzile numerotate ca în lista alăturată" width="1600" height="720" loading="lazy">
<i class="zone" style="left: 17%; top: 72%"></i><i class="zone" style="left: 61%; top: 72%"></i>
<span class="key" style="left: 72%; top: 88%; width: 5%" aria-hidden="true">E</span><span class="key" style="left: 78%; top: 88%; width: 5%" aria-hidden="true">R</span><span class="key" style="left: 86%; top: 86.5%; width: 6.25%" aria-hidden="true">PARRY</span><span class="key" style="left: 95%; top: 78%; width: 7.5%" aria-hidden="true">DASH</span>
<span class="mark" style="left: 17%; top: 46%" aria-hidden="true">1</span><span class="mark" style="left: 61%; top: 46%" aria-hidden="true">2</span><span class="mark" style="left: 78%; top: 68%" aria-hidden="true">3</span><span class="mark" style="left: 89%; top: 30%" aria-hidden="true">4</span><span class="mark" style="left: 21%; top: 24%" aria-hidden="true">5</span>
</div>
<div>
<h2>Cum se joacă</h2>
<ol class="controls">
<li><strong>Mergi:</strong> trage cu degetul în stânga ecranului.</li>
<li><strong>Tragi:</strong> împinge joystickul din dreapta spre țintă și ține-l așa. O atingere scurtă înseamnă un singur foc.</li>
<li><strong>Butoane:</strong> E interacționează și te scoate din nivel, R reîncarcă, DASH accelerează, PARRY se deblochează pe parcurs.</li>
<li><strong>Inventar:</strong> atinge un slot ca să-l alegi, ține apăsat ca să vezi ce face obiectul.</li>
<li><strong>Harta:</strong> camerele vizitate sunt albastre.</li>
</ol>
</div>
</div>

<div class="wrap duo" style="padding-top: 0">
<div>
<h2>Clasament</h2>
<p>La finalul unei partide apasă Submit score și alege o poreclă, nu numele tău real: porecla și scorul sunt vizibile tuturor.</p>
<?php if ($top): ?>
<ol class="podium">
<?php foreach ($top as $i => $row): ?>
<li><span class="rank"><?= $i + 1 ?></span><span class="who"><?= h($row['name']) ?></span><span class="pts"><?= (int) $row['points'] ?></span></li>
<?php endforeach; ?>
</ol>
<?php endif; ?>
<a class="button secondary" href="leaderboard.php">Vezi clasamentul</a>
</div>
<div>
<h2>Spune-ne cum a fost</h2>
<p>Joacă 15–30 de minute, apoi apasă Feedback în meniul jocului: completează singur modelul telefonului. Formularul durează 2–3 minute și ne ajută direct la versiunea finală.</p>
<a class="button secondary" href="feedback.php">Lasă feedback</a>
</div>
</div>
</section>
</main>

<footer><p>Proiect de facultate. Versiune de test, nu e publicată în Play Store. Formularul nu cere și nu salvează date personale. Dacă jocul se închide neașteptat, la următoarea pornire trimite automat un raport tehnic (versiunea jocului, modelul telefonului, versiunea de Android și primele rânduri ale erorii), fără date personale. Scorul se trimite doar dacă apeși „Submit score”: se salvează porecla aleasă, scorul, nivelul, inamicii uciși, timpul și versiunea jocului.</p></footer>
</body>
</html>
