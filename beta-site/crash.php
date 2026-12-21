<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';

header('Content-Type: text/plain; charset=utf-8');
header('X-Robots-Tag: noindex');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    header('Allow: POST');
    exit('POST only');
}

$row = ['primit' => gmdate('c')];
foreach (AUTO as $key => $max) {
    $row[$key] = clip($_POST[$key] ?? '', $max);
}
if ($row['eroare'] === '' || $row['versiune'] === '') {
    http_response_code(400);
    exit('missing fields');
}

try {
    if (rate_limited()) {
        http_response_code(429);
        exit('too many reports');
    }
    if (!store_crash($row)) {
        http_response_code(500);
        exit('not saved');
    }
} catch (PDOException $e) {
    error_log('crash report not saved: ' . $e->getMessage());
    http_response_code(503);
    exit('database unavailable');
}
echo 'ok';
