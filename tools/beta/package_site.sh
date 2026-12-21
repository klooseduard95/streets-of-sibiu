#!/bin/bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SITE="$ROOT/beta-site"
OUT="$ROOT/dist"
missing=0
[ -f "$SITE/config.php" ] || { echo "Lipsește beta-site/config.php: rulați php tools/beta/make_config.php" >&2; missing=1; }
APK=""
if [ -f "$SITE/config.php" ]; then
  APK=$(php -d display_errors=0 -r '$c = require $argv[1]; echo $c["apk_file"] ?? "";' "$SITE/config.php" 2>/dev/null || true)
fi
if [ -f "$SITE/config.php" ]; then [ -n "$APK" ] && [ -f "$SITE/$APK" ] || { echo "Lipsește APK-ul din config.php ($APK): rulați tools/beta/build_beta.sh" >&2; missing=1; }; fi
[ -f "$SITE/images/qr.png" ] || { echo "Lipsește images/qr.png: rulați tools/beta/make_qr.py" >&2; missing=1; }
[ "$missing" -eq 0 ] || exit 1
mkdir -p "$OUT"
ZIP="$OUT/mobile-klooseduard-ro.zip"
rm -f "$ZIP"
cd "$SITE"
zip -q -r "$ZIP" . -x "README.md" ".gitignore" "config.sample.php" "data/feedback.sqlite*" "*.DS_Store"
chmod 600 "$ZIP"
echo "Arhivă: $ZIP"
unzip -l "$ZIP" | awk 'NR>3 && $4 != "" {print "  " $4}' | grep -v -- "----"
