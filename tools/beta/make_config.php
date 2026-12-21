<?php
declare(strict_types=1);

$target = $argv[1] ?? (dirname(__DIR__, 2) . '/beta-site/config.php');
$version = $argv[2] ?? '1.0-beta1';
if (is_file($target)) {
    fwrite(STDERR, "$target există deja; ștergeți-l dacă vreți unul nou.\n");
    exit(1);
}
$alphabet = 'abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789';
$password = '';
for ($i = 0; $i < 16; $i++) {
    $password .= $alphabet[random_int(0, strlen($alphabet) - 1)];
}
$config = [
    'secret' => bin2hex(random_bytes(32)),
    'admin_password_hash' => password_hash($password, PASSWORD_DEFAULT),
    'data_dir' => '__DIR__ . \'/data\'',
    'apk_file' => "streets-of-sibiu-$version.apk",
    'version' => $version,
];
$php = "<?php\nreturn [\n";
foreach ($config as $key => $value) {
    $php .= "    '$key' => " . ($key === 'data_dir' ? $value : var_export($value, true)) . ",\n";
}
$php .= "];\n";
file_put_contents($target, $php);
chmod($target, 0600);
echo "Scris: $target\nParola pentru results.php: $password\nPăstrați-o într-un loc sigur; nu se mai afișează.\n";
