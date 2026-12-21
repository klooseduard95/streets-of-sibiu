<?php
declare(strict_types=1);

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
const STORAGE_GUARD = "<?php exit; ?>\n";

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

function data_dir(): string
{
    $dir = config()['data_dir'] ?? (__DIR__ . '/data');
    if (!is_dir($dir)) {
        mkdir($dir, 0750, true);
    }
    return rtrim($dir, '/');
}

function h(mixed $value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function clip(?string $value, int $max): string
{
    $value = trim(str_replace("\0", '', (string) $value));
    return mb_substr($value, 0, $max, 'UTF-8');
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

function rate_limited(): bool
{
    $file = data_dir() . '/rate.php';
    $key = hash_hmac('sha256', $_SERVER['REMOTE_ADDR'] ?? 'unknown', config()['secret']);
    $now = time();
    $handle = fopen($file, 'c+');
    if ($handle === false) {
        return false;
    }
    flock($handle, LOCK_EX);
    $raw = stream_get_contents($handle);
    $state = json_decode(substr((string) $raw, strlen(STORAGE_GUARD)), true) ?: [];
    $state = array_filter($state, fn($times) => is_array($times) && max($times) > $now - 600);
    $recent = array_values(array_filter($state[$key] ?? [], fn($t) => $t > $now - 600));
    $limited = count($recent) >= 5;
    if (!$limited) {
        $recent[] = $now;
    }
    $state[$key] = $recent;
    ftruncate($handle, 0);
    rewind($handle);
    fwrite($handle, STORAGE_GUARD . json_encode($state));
    flock($handle, LOCK_UN);
    fclose($handle);
    return $limited;
}

function store_response(array $row): bool
{
    $file = data_dir() . '/responses.php';
    $handle = fopen($file, 'c+');
    if ($handle === false) {
        return false;
    }
    flock($handle, LOCK_EX);
    if (fstat($handle)['size'] === 0) {
        fwrite($handle, STORAGE_GUARD);
    }
    fseek($handle, 0, SEEK_END);
    $ok = fwrite($handle, json_encode($row, JSON_UNESCAPED_UNICODE) . "\n") !== false;
    fflush($handle);
    flock($handle, LOCK_UN);
    fclose($handle);
    return $ok;
}

function load_responses(): array
{
    $file = data_dir() . '/responses.php';
    if (!is_file($file)) {
        return [];
    }
    $rows = [];
    foreach (file($file, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES) as $i => $line) {
        if ($i === 0 && str_starts_with($line, '<?php')) {
            continue;
        }
        $row = json_decode($line, true);
        if (is_array($row)) {
            $rows[] = $row;
        }
    }
    return $rows;
}

function columns(): array
{
    return array_merge(['primit'], array_keys(AUTO), array_keys(CHOICES), array_keys(RATINGS), ['dificultate'], array_keys(TEXTS));
}
