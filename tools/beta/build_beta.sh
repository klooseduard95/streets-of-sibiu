#!/bin/bash
set -euo pipefail
if [ $# -lt 1 ]; then
  echo "Folosire: tools/beta/build_beta.sh https://domeniul-vostru/streets-of-sibiu/feedback.php" >&2
  exit 1
fi
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
./gradlew -q :app:assembleRelease -Psos.feedbackUrl="$1"
VERSION=$(grep -o 'versionName = "[^"]*"' app/build.gradle.kts | sed 's/.*"\(.*\)"/\1/')
cp app/build/outputs/apk/release/app-release.apk "beta-site/streets-of-sibiu-$VERSION.apk"
echo "APK: beta-site/streets-of-sibiu-$VERSION.apk (versiunea $VERSION, feedback: $1)"
echo "În beta-site/config.php: 'apk_file' => 'streets-of-sibiu-$VERSION.apk', 'version' => '$VERSION'"
