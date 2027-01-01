<?php
declare(strict_types=1);

if (PHP_VERSION_ID < 70400) {
    http_response_code(500);
    exit('Site-ul cere PHP 7.4 sau mai nou (recomandat 8.2+). Versiunea serverului: ' . PHP_VERSION);
}

if (!function_exists('str_contains')) {
    function str_contains(string $haystack, string $needle): bool
    {
        return $needle === '' || strpos($haystack, $needle) !== false;
    }
}

if (!function_exists('str_starts_with')) {
    function str_starts_with(string $haystack, string $needle): bool
    {
        return strncmp($haystack, $needle, strlen($needle)) === 0;
    }
}

const RATINGS = [
    'controale' => 'Controalele pe ecran (mers, țintire, butoane)',
    'grafica' => 'Grafica',
    'sunet' => 'Muzica și sunetele',
    'fluiditate' => 'Fluiditatea (jocul merge fără sacadări)',
    'general' => 'Impresia generală',
];

const DIFFICULTY = ['1' => 'Mult prea ușor', '2' => 'Ușor', '3' => 'Potrivit', '4' => 'Greu', '5' => 'Mult prea greu'];

const CHOICES = [
    'timp' => ['label' => 'Cât ai jucat în total?', 'options' => ['sub10' => 'Sub 10 minute', '10-30' => '10–30 de minute', '30-60' => '30–60 de minute', 'peste60' => 'Peste o oră']],
    'nivel' => ['label' => 'Până la ce nivel ai ajuns?', 'options' => ['1' => 'Nivelul 1', '2' => 'Nivelul 2', '3' => 'Nivelul 3', '4' => 'Nivelul 4', '5' => 'Nivelul 5', '6' => 'Nivelul 6', '7' => 'Nivelul 7', '8' => 'Nivelul 8 (boss)', 'castigat' => 'Am câștigat jocul']],
    'cadere' => ['label' => 'S-a închis jocul singur?', 'options' => ['nu' => 'Nu', 'odata' => 'O dată', 'des' => 'De mai multe ori']],
    'recomanda' => ['label' => 'L-ai recomanda unui prieten?', 'options' => ['da' => 'Da', 'poate' => 'Poate', 'nu' => 'Nu']],
];

const TEXTS = [
    'placut' => 'Ce ți-a plăcut cel mai mult?',
    'probleme' => 'Ce nu a mers sau te-a încurcat?',
    'dorinte' => 'Ce ai vrea să apară într-o versiune viitoare?',
];

const AUTO = ['versiune' => 64, 'telefon' => 120, 'android' => 64, 'eroare' => 1500];
const TEXT_MAX = 2000;
const UNKNOWN = 'Nu știu';
const DEVICE = ['versiune' => 'Versiunea jocului', 'telefon' => 'Modelul telefonului', 'android' => 'Versiunea de Android'];
const ANDROID_MIN = 6;
const ANDROID_MAX = 17;
const PHONE_BRANDS = ['Samsung Galaxy', 'Xiaomi Redmi', 'Xiaomi', 'POCO', 'Motorola moto', 'Google Pixel', 'Huawei', 'Honor', 'OnePlus', 'OPPO', 'realme', 'vivo', 'Nokia', 'Sony Xperia', 'Nothing Phone', 'ASUS'];

function config(): array
{
    static $config = null;
    if ($config === null) {
        $file = __DIR__ . '/config.php';
        if (!is_file($file)) {
            http_response_code(500);
            exit('Lipsește config.php (copiați config.sample.php și completați-l).');
        }
        $config = require $file;
    }
    return $config;
}

function game_versions(): array
{
    $current = (string) (config()['version'] ?? '');
    if (preg_match('/^(.*beta)(\d{1,2})$/', $current, $match) !== 1) {
        return $current === '' ? [] : [$current];
    }
    return array_map(fn($n) => $match[1] . $n, range(max(1, (int) $match[2]), 1));
}

function android_versions(): array
{
    return array_map(fn($n) => 'Android ' . $n, range(ANDROID_MAX, ANDROID_MIN));
}

function h($value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function clip($value, int $max): string
{
    if (!is_scalar($value)) {
        return '';
    }
    $value = trim(str_replace("\0", '', (string) $value));
    return function_exists('mb_substr') ? mb_substr($value, 0, $max, 'UTF-8') : utf8_prefix($value, $max);
}

function utf8_prefix(string $value, int $max): string
{
    if ($max <= 0) {
        return '';
    }
    if (preg_match('/^.{0,' . $max . '}/su', $value, $match) === 1) {
        return $match[0];
    }
    return substr($value, 0, $max);
}

function form_token(): string
{
    $time = (string) time();
    return $time . '.' . hash_hmac('sha256', $time, config()['secret']);
}

function token_age(?string $token): ?int
{
    if (!is_string($token) || !str_contains($token, '.')) {
        return null;
    }
    [$time, $mac] = explode('.', $token, 2);
    if (!ctype_digit($time) || !hash_equals(hash_hmac('sha256', $time, config()['secret']), $mac)) {
        return null;
    }
    return time() - (int) $time;
}

function db(): PDO
{
    static $pdo = null;
    if ($pdo !== null) {
        return $pdo;
    }
    $config = config();
    $dsn = $config['db_dsn'] ?? ('sqlite:' . __DIR__ . '/data/feedback.sqlite');
    $pdo = new PDO($dsn, $config['db_user'] ?? null, $config['db_pass'] ?? null, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
        PDO::ATTR_TIMEOUT => 10,
    ]);
    if (str_starts_with($dsn, 'sqlite:')) {
        $pdo->exec('PRAGMA busy_timeout = 10000');
        with_retry(fn() => $pdo->query('PRAGMA journal_mode = WAL')->fetchColumn());
    }
    with_retry(fn() => ensure_schema($pdo));
    return $pdo;
}

function with_retry(callable $operation)
{
    for ($attempt = 1; ; $attempt++) {
        try {
            return $operation();
        } catch (PDOException $e) {
            $busy = str_contains($e->getMessage(), 'locked') || str_contains($e->getMessage(), 'busy') || ($e->errorInfo[1] ?? 0) === 1213;
            if (!$busy || $attempt >= 5) {
                throw $e;
            }
            usleep(random_int(30000, 120000) * $attempt);
        }
    }
}

function is_mysql(PDO $pdo): bool
{
    return $pdo->getAttribute(PDO::ATTR_DRIVER_NAME) === 'mysql';
}

function ensure_schema(PDO $pdo): void
{
    $mysql = is_mysql($pdo);
    $id = $mysql ? 'BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY' : 'INTEGER PRIMARY KEY AUTOINCREMENT';
    $short = $mysql ? 'VARCHAR(32)' : 'TEXT';
    $columns = ["id $id", 'primit ' . ($mysql ? 'VARCHAR(32)' : 'TEXT') . ' NOT NULL'];
    foreach (AUTO as $key => $max) {
        $columns[] = "$key " . ($mysql ? ($max > 255 ? 'TEXT' : "VARCHAR($max)") : 'TEXT') . ' NOT NULL';
    }
    foreach (array_keys(CHOICES) as $key) {
        $columns[] = "$key $short NOT NULL";
    }
    foreach (array_merge(array_keys(RATINGS), ['dificultate']) as $key) {
        $columns[] = "$key " . ($mysql ? 'TINYINT UNSIGNED' : 'INTEGER') . ' NOT NULL';
    }
    foreach (array_keys(TEXTS) as $key) {
        $columns[] = "$key TEXT NOT NULL";
    }
    $suffix = $mysql ? ' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci' : '';
    $pdo->exec('CREATE TABLE IF NOT EXISTS feedback (' . implode(', ', $columns) . ')' . $suffix);
    $pdo->exec('CREATE TABLE IF NOT EXISTS rate_limit (client CHAR(64) NOT NULL, at INTEGER NOT NULL)' . $suffix);
    $crashColumns = ["id $id", 'primit ' . ($mysql ? 'VARCHAR(32)' : 'TEXT') . ' NOT NULL'];
    foreach (AUTO as $key => $max) {
        $crashColumns[] = "$key " . ($mysql ? ($max > 255 ? 'TEXT' : "VARCHAR($max)") : 'TEXT') . ' NOT NULL';
    }
    $pdo->exec('CREATE TABLE IF NOT EXISTS crashes (' . implode(', ', $crashColumns) . ')' . $suffix);
    $pdo->exec("CREATE TABLE IF NOT EXISTS scores (id $id, primit $short NOT NULL, partida CHAR(36) NOT NULL UNIQUE, porecla VARCHAR(64) NOT NULL, cheie VARCHAR(64) NOT NULL, puncte INTEGER NOT NULL, nivel INTEGER NOT NULL, ucisi INTEGER NOT NULL, secunde INTEGER NOT NULL, castigat INTEGER NOT NULL, versiune VARCHAR(64) NOT NULL)" . $suffix);
}

function rate_limited(): bool
{
    return with_retry(fn() => check_rate(db()));
}

function check_rate(PDO $pdo): bool
{
    $client = hash_hmac('sha256', $_SERVER['REMOTE_ADDR'] ?? 'unknown', config()['secret']);
    $now = time();
    $pdo->prepare('DELETE FROM rate_limit WHERE at < ?')->execute([$now - 600]);
    $count = $pdo->prepare('SELECT COUNT(*) FROM rate_limit WHERE client = ?');
    $count->execute([$client]);
    if ((int) $count->fetchColumn() >= (int) (config()['rate_limit'] ?? 30)) {
        return true;
    }
    $pdo->prepare('INSERT INTO rate_limit (client, at) VALUES (?, ?)')->execute([$client, $now]);
    return false;
}

function store_response(array $row): bool
{
    $columns = columns();
    $sql = 'INSERT INTO feedback (' . implode(', ', $columns) . ') VALUES (' . implode(', ', array_fill(0, count($columns), '?')) . ')';
    try {
        return with_retry(fn() => db()->prepare($sql)->execute(array_map(fn($c) => $row[$c] ?? '', $columns)));
    } catch (PDOException $e) {
        error_log('feedback insert failed: ' . $e->getMessage());
        return false;
    }
}

function store_crash(array $row): bool
{
    $columns = array_merge(['primit'], array_keys(AUTO));
    $sql = 'INSERT INTO crashes (' . implode(', ', $columns) . ') VALUES (' . implode(', ', array_fill(0, count($columns), '?')) . ')';
    return with_retry(fn() => db()->prepare($sql)->execute(array_map(fn($c) => $row[$c] ?? '', $columns)));
}

function load_crashes(): array
{
    return db()->query('SELECT primit, ' . implode(', ', array_keys(AUTO)) . ' FROM crashes ORDER BY id')->fetchAll();
}

function load_responses(): array
{
    return db()->query('SELECT ' . implode(', ', columns()) . ' FROM feedback ORDER BY id')->fetchAll();
}

function columns(): array
{
    return array_merge(['primit'], array_keys(AUTO), array_keys(CHOICES), array_keys(RATINGS), ['dificultate'], array_keys(TEXTS));
}

const SCORE_TOP = 10;
const SCORE_PAGE = 50;
const BLOCKED_WORDS = ['pula', 'pizd', 'muie', 'futu', 'fute', 'curva', 'coaie', 'cacat', 'tigan', 'bozgor', 'fuck', 'shit', 'bitch', 'cunt', 'nigg', 'fagg', 'nazi', 'hitler', 'porn'];

function clean_nickname($value): ?string
{
    $name = preg_replace('/\s+/u', ' ', clip($value, 64));
    if ($name === null || preg_match('/^[\p{Latin}0-9 _.-]{2,16}$/u', $name) !== 1 || preg_match('/[\p{Latin}0-9]/u', $name) !== 1) {
        return null;
    }
    $plain = strtolower(strtr($name, ['ă' => 'a', 'â' => 'a', 'î' => 'i', 'ș' => 's', 'ş' => 's', 'ț' => 't', 'ţ' => 't', 'Ă' => 'a', 'Â' => 'a', 'Î' => 'i', 'Ș' => 's', 'Ş' => 's', 'Ț' => 't', 'Ţ' => 't']));
    $plain = preg_replace('/[^a-z]/', '', strtr($plain, ['0' => 'o', '1' => 'i', '3' => 'e', '4' => 'a', '5' => 's', '7' => 't']));
    foreach (BLOCKED_WORDS as $word) {
        if (str_contains($plain, $word)) {
            return null;
        }
    }
    return $name;
}

function plausible_score(array $row): bool
{
    $level = $row['nivel'];
    $won = $row['castigat'] === 1;
    if ($row['castigat'] > 1 || $level < 1 || $level > 200 || ($won !== ($level > 8) && $level !== 8) || $row['puncte'] < 1) {
        return false;
    }
    if ($row['secunde'] < ($level - 1) * 5 || $row['secunde'] > 86400 || $row['ucisi'] > 20 + $row['secunde'] * 5) {
        return false;
    }
    if ($won && ($row['victorie'] < 35 || $row['victorie'] > $row['secunde'] || $row['secunde'] - $row['victorie'] < ($level - 9) * 5)) {
        return false;
    }
    $cleared = $won && $level === 8 ? 8 : $level - 1;
    $killPoints = $row['puncte'] - 50 * $cleared * ($cleared + 1);
    if ($won) {
        $killPoints -= 1000 + max(0, 1800 - $row['victorie']);
    }
    $limit = $row['ucisi'] * 50 + ($row['ucisi'] > 0 ? 450 * intdiv($level, 8) + 150 * intdiv($level, 4) : 0);
    return $killPoints >= 0 && $killPoints % 10 === 0 && $killPoints <= $limit;
}

function name_key(string $name): string
{
    return function_exists('mb_strtolower') ? mb_strtolower($name, 'UTF-8') : strtolower($name);
}

function store_score(array $row): void
{
    $columns = ['primit', 'partida', 'porecla', 'cheie', 'puncte', 'nivel', 'ucisi', 'secunde', 'castigat', 'versiune'];
    $row['cheie'] = name_key($row['porecla']);
    $sql = 'INSERT INTO scores (' . implode(', ', $columns) . ') VALUES (' . implode(', ', array_fill(0, count($columns), '?')) . ')';
    try {
        with_retry(fn() => db()->prepare($sql)->execute(array_map(fn($c) => $row[$c], $columns)));
    } catch (PDOException $e) {
        if (($e->errorInfo[0] ?? '') !== '23000') {
            throw $e;
        }
    }
}

function ranked_scores(): array
{
    $ranked = [];
    foreach (db()->query('SELECT porecla, cheie, puncte, nivel, secunde, castigat FROM scores ORDER BY puncte DESC, id') as $row) {
        $key = 'k' . $row['cheie'];
        if (!isset($ranked[$key])) {
            $ranked[$key] = ['name' => $row['porecla'], 'points' => (int) $row['puncte'], 'level' => (int) $row['nivel'], 'seconds' => (int) $row['secunde'], 'won' => (int) $row['castigat'] === 1];
        }
    }
    return $ranked;
}

function top_scores(int $limit): array
{
    return array_slice(array_values(ranked_scores()), 0, $limit);
}

function score_rank(string $name): int
{
    $index = array_search('k' . name_key($name), array_keys(ranked_scores()), true);
    return $index === false ? 0 : $index + 1;
}
