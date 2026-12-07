#!/usr/bin/env bash
set -euo pipefail

TARGET=""
FORCE=0

while [[ $# -gt 0 ]]; do
  case "$1" in
    --target|-t) TARGET="$2"; shift 2 ;;
    --force|-f) FORCE=1; shift ;;
    *) echo "Unknown arg: $1" >&2; exit 1 ;;
  esac
done

if [[ -z "$TARGET" ]]; then
  echo "Usage: setup-lab.sh --target <directory> [--force]" >&2
  exit 1
fi

KIT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$KIT_DIR/../../.." && pwd)"

if [[ -d "$TARGET" ]] && [[ -n "$(ls -A "$TARGET" 2>/dev/null || true)" ]] && [[ "$FORCE" -ne 1 ]]; then
  echo "Target directory '$TARGET' already exists and is non-empty. Pass --force to overwrite." >&2
  exit 1
fi

mkdir -p "$TARGET/.github" "$TARGET/sampleapp"
for entry in "$REPO_ROOT/sampleapp/"*; do
  name="$(basename "$entry")"
  if [[ "$name" != "out" ]]; then
    cp -R "$entry" "$TARGET/sampleapp/"
  fi
done
cp "$REPO_ROOT/.gitignore" "$TARGET/.gitignore"
echo "Initialized clean pre-Lab-1 learner workspace at: $TARGET"
