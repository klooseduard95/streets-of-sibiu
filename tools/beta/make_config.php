<?php
declare(strict_types=1);

$target = $argv[1] ?? (dirname(__DIR__, 2) . '/beta-site/config.php');
$version = $argv[2] ?? '1.0-beta1';
if (is_file($target)) {
    fwrite(STDERR, "$target există deja; ștergeți-l dacă vreți unul nou.\n");
    exit(1);
}

function ask(string $question, string $default = '', bool $secret = false): string
{
    $env = getenv('SOS_' . strtoupper(preg_replace('/\W+/', '_', $question)));
    if ($env !== false) {
        return $env;
    }
    echo $question . ($default !== '' ? " [$default]" : '') . ': ';
    $hidden = $secret && stream_isatty(STDIN);
    if ($hidden) {
        shell_exec('stty -echo');
    }
    $answer = trim((string) fgets(STDIN));
    if ($hidden) {
        shell_exec('stty echo');
        echo "\n";
    }
    return $answer === '' ? $default : $answer;
}

echo "Datele bazei MySQL create în cPanel (MySQL Databases):\n";
$host = ask('db host', 'localhost');
$name = ask('db name');
$user = ask('db user');
$pass = ask('db pass', '', true);

[$hostOnly, $port] = array_pad(explode(':', $host, 2), 2, '');
$alphabet = 'abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789';
$password = '';
for ($i = 0; $i < 16; $i++) {
    $password .= $alphabet[random_int(0, strlen($alphabet) - 1)];
}
$config = [
    'secret' => bin2hex(random_bytes(32)),
    'admin_password_hash' => password_hash($password, PASSWORD_DEFAULT),
    'db_dsn' => 'mysql:host=' . $hostOnly . ($port !== '' ? ";port=$port" : '') . ";dbname=$name;charset=utf8mb4",
    'db_user' => $user,
    'db_pass' => $pass,
    'apk_file' => "streets-of-sibiu-$version.apk",
    'version' => $version,
];
file_put_contents($target, "<?php\nreturn " . var_export($config, true) . ";\n");
chmod($target, 0600);
echo "Scris: $target\nParola pentru results.php: $password\nPăstrați-o într-un loc sigur; nu se mai afișează.\n";
