<?php
declare(strict_types=1);
require __DIR__ . '/lib.php';

header('Content-Type: application/json; charset=utf-8');
header('X-Robots-Tag: noindex');
header('Cache-Control: no-store');

function reply(int $status, array $data): void
{
    http_response_code($status);
    exit(json_encode($data, JSON_UNESCAPED_UNICODE));
}

try {
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        reply(200, ['ok' => true, 'rank' => 0, 'top' => top_scores(SCORE_TOP)]);
    }
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        header('Allow: GET, POST');
        reply(405, ['ok' => false, 'error' => 'method']);
    }
    $row = ['primit' => gmdate('c'), 'porecla' => clean_nickname($_POST['porecla'] ?? ''), 'partida' => clip($_POST['partida'] ?? '', 36), 'versiune' => clip($_POST['versiune'] ?? '', 64)];
    foreach (['puncte', 'nivel', 'ucisi', 'secunde', 'castigat'] as $key) {
        $value = clip($_POST[$key] ?? '', 9);
        if (!ctype_digit($value)) {
            reply(400, ['ok' => false, 'error' => 'fields']);
        }
        $row[$key] = (int) $value;
    }
    $victory = clip($_POST['victorie'] ?? '', 9);
    $row['victorie'] = ctype_digit($victory) ? (int) $victory : $row['secunde'];
    if ($row['porecla'] === null) {
        reply(400, ['ok' => false, 'error' => 'nickname']);
    }
    if (preg_match('/^[0-9a-f-]{36}$/', $row['partida']) !== 1 || !plausible_score($row)) {
        reply(400, ['ok' => false, 'error' => 'score']);
    }
    if (rate_limited()) {
        reply(429, ['ok' => false, 'error' => 'limit']);
    }
    store_score($row);
    reply(200, ['ok' => true, 'rank' => score_rank($row['porecla']), 'top' => top_scores(SCORE_TOP)]);
} catch (PDOException $e) {
    error_log('scores database error: ' . $e->getMessage());
    reply(503, ['ok' => false, 'error' => 'database']);
}
