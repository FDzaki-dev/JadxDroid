#!/usr/bin/env bash
# Shortcut harian JadxDroid. Daftar perintah: docs/SHORTCUTS.md
set -euo pipefail
SELF="$(cd "$(dirname "$0")" && pwd)/$(basename "$0")"
cd "$(dirname "$SELF")/.."
DEST="${HOME}/storage/downloads"

last_run() { # <workflow file> <extra gh filter...>
  gh run list --workflow "$1" --branch main --limit 1 "${@:2}" --json databaseId --jq '.[0].databaseId // empty'
}
fetch() { # <run id> <artifact pattern>
  [ -n "$1" ] || { echo "Tidak ada run."; exit 1; }
  gh run download "$1" -p "$2" -D "$DEST/JadxDroid-run$1"
  echo "Tersimpan di $DEST/JadxDroid-run$1"
}

case "${1:-help}" in
  st) git status -sb ;;
  log) git log --oneline -10 ;;
  push)
    [ -n "${2:-}" ] || { echo 'Pakai: jd push "pesan"'; exit 1; }
    git add -A && git commit -m "$2" && git push origin main ;;
  runs) gh run list --limit 8 ;;
  apk) fetch "$(last_run android-apk.yml --status success)" 'apk-*' ;;
  report) fetch "$(last_run android-ci.yml --status completed)" 'JD_report_*' ;;
  release)
    [ -z "$(git status --porcelain)" ] || { echo "Ada perubahan belum di-commit."; exit 1; }
    git fetch -q origin main
    [ "$(git rev-parse HEAD)" = "$(git rev-parse FETCH_HEAD)" ] || { echo "HEAD belum sama dengan origin/main."; exit 1; }
    VER="$(grep -m1 -oE '^## [0-9]+\.[0-9]+\.[0-9]+-android\.[0-9]+' CHANGELOG.md | cut -c4-)"
    [ -z "$(git ls-remote --tags origin "v$VER")" ] || { echo "Tag v$VER sudah ada, naikkan N."; exit 1; }
    read -r -p "Rilis v$VER? (y/N) " ok
    [ "$ok" = "y" ] || exit 0
    git tag -a "v$VER" -m "JadxDroid $VER" && git push origin "v$VER" ;;
  open) gh repo view --web ;;
  alias)
    grep -q '^jd()' ~/.bashrc 2>/dev/null || printf 'jd() { bash "%s" "$@"; }\n' "$SELF" >> ~/.bashrc
    echo "Buka ulang Termux, lalu ketik: jd st" ;;
  *) echo "Perintah: st log push runs apk report release open alias" ;;
esac
