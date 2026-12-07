#!/usr/bin/env bash
# AI Generated
set -euo pipefail

APP_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
"$APP_ROOT/build.sh"
java -cp "$APP_ROOT/out/main:$APP_ROOT/out/test" sampleapp.TestRunner
