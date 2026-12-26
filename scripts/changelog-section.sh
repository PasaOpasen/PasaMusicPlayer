#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CHANGELOG="$ROOT/CHANGELOG.md"
VERSION="${1:-}"

if [[ ! -f "$CHANGELOG" ]]; then
  echo "Нет файла $CHANGELOG." >&2
  exit 1
fi

if [[ -z "$VERSION" ]]; then
  VERSION="$("$ROOT/scripts/read-version.sh" name)"
fi

awk -v version="$VERSION" '
  BEGIN { printing = 0; found = 0; started = 0 }
  /^## / {
    if (printing) exit
    heading = $0
    sub(/^##[[:space:]]+/, "", heading)
    sub(/[[:space:]]+$/, "", heading)
    if (heading == version) {
      printing = 1
      found = 1
    }
    next
  }
  printing && !started && $0 ~ /^[[:space:]]*$/ { next }
  printing { started = 1; print }
  END {
    if (!found) exit 2
  }
' "$CHANGELOG"
