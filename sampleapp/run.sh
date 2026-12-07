#!/usr/bin/env bash
# AI Generated
set -euo pipefail

APP_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ ! -f "$APP_ROOT/out/main/sampleapp/Main.class" ]; then
  "$APP_ROOT/build.sh"
fi
cd "$APP_ROOT"
exec java -cp "$APP_ROOT/out/main" sampleapp.Main "$@"
