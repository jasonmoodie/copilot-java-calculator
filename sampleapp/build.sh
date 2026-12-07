#!/usr/bin/env bash
# AI Generated
set -euo pipefail

APP_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_MAIN="$APP_ROOT/out/main"
OUT_TEST="$APP_ROOT/out/test"

rm -rf "$APP_ROOT/out"
mkdir -p "$OUT_MAIN" "$OUT_TEST"

find "$APP_ROOT/src" -name "*.java" -print0 | xargs -0 javac --release 21 -encoding UTF-8 -d "$OUT_MAIN"
mkdir -p "$OUT_MAIN/sampleapp/web"
cp -R "$APP_ROOT/src/sampleapp/web/"* "$OUT_MAIN/sampleapp/web/"

find "$APP_ROOT/test" -name "*.java" -print0 | xargs -0 javac --release 21 -encoding UTF-8 -cp "$OUT_MAIN" -d "$OUT_TEST"
echo "Build succeeded."
