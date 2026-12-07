#!/usr/bin/env bash
set -euo pipefail

STAGE=""
ROOT_DIR=""
FORCE=0

while [[ $# -gt 0 ]]; do
  case "$1" in
    --stage|-s) STAGE="$2"; shift 2 ;;
    --root|-r) ROOT_DIR="$2"; shift 2 ;;
    --force|-f) FORCE=1; shift ;;
    *) echo "Unknown arg: $1" >&2; exit 1 ;;
  esac
done

if [[ -z "$STAGE" ]]; then
  echo "Usage: catch-up.sh --stage starter|lab1|lab2|lab3|finished [--root <dir>] [--force]" >&2
  exit 1
fi

KIT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
FUNDAMENTALS_DIR="$(cd "$KIT_DIR/.." && pwd)"
SOURCE_REPO_ROOT="$(cd "$FUNDAMENTALS_DIR/../.." && pwd)"
TARGET_ROOT="${ROOT_DIR:-$SOURCE_REPO_ROOT}"

INSTR_DEST="$TARGET_ROOT/.github/copilot-instructions.md"
APP_DEST="$TARGET_ROOT/app"

if [[ "$FORCE" -ne 1 ]]; then
  if [[ "$STAGE" == "starter" ]] && { [[ -f "$INSTR_DEST" ]] || [[ -d "$APP_DEST" ]]; }; then
    echo "Refusing to delete existing learner files without --force." >&2
    exit 1
  fi
  if [[ "$STAGE" =~ ^(lab1|lab2|lab3|finished)$ ]] && [[ -f "$INSTR_DEST" ]]; then
    echo "'.github/copilot-instructions.md' already exists. Pass --force to overwrite." >&2
    exit 1
  fi
  if [[ "$STAGE" =~ ^(lab2|lab3|finished)$ ]] && [[ -d "$APP_DEST" ]]; then
    echo "'app/' already exists. Pass --force to overwrite." >&2
    exit 1
  fi
fi

if [[ "$STAGE" == "starter" ]]; then
  rm -f "$INSTR_DEST"
  rm -rf "$APP_DEST"
  echo "Workspace reset to 'starter' at: $TARGET_ROOT"
  exit 0
fi

mkdir -p "$TARGET_ROOT/.github"
cp "$FUNDAMENTALS_DIR/solutions/lab-01/.github/copilot-instructions.md" "$INSTR_DEST"

if [[ "$STAGE" == "lab1" ]]; then
  if [[ "$FORCE" -eq 1 ]]; then rm -rf "$APP_DEST"; fi
  echo "Caught up to 'lab1' at: $TARGET_ROOT"
  exit 0
fi

rm -rf "$APP_DEST"
mkdir -p "$APP_DEST"
for entry in "$SOURCE_REPO_ROOT/sampleapp/"*; do
  name="$(basename "$entry")"
  if [[ "$name" != "out" ]]; then
    cp -R "$entry" "$APP_DEST/"
  fi
done

if [[ "$STAGE" == "lab2" ]]; then
  echo "Caught up to 'lab2' at: $TARGET_ROOT"
  exit 0
fi

mkdir -p "$APP_DEST/ui-tests"
for entry in "$FUNDAMENTALS_DIR/solutions/lab-03/ui-tests/"*; do
  name="$(basename "$entry")"
  if [[ "$name" != "node_modules" && "$name" != "playwright-report" && "$name" != "test-results" ]]; then
    cp -R "$entry" "$APP_DEST/ui-tests/"
  fi
done

echo "Caught up to '$STAGE' at: $TARGET_ROOT"
