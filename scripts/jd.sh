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
    # Version: a CHANGELOG section not tagged yet wins; otherwise the newest release tag with N + 1.
    TAGS="$(git ls-remote --tags --refs origin 'v*-android.*' | sed 's#.*refs/tags/v##' | sort -V)"
    LAST="$(tail -n 1 <<< "$TAGS")"
    VER="$(grep -m1 -oE '^## [0-9]+\.[0-9]+\.[0-9]+-android\.[0-9]+' CHANGELOG.md | cut -c4- || true)"
    NEW_SECTION=""
    if [ -z "$VER" ] || grep -qxF "$VER" <<< "$TAGS" || [ "$(printf '%s\n%s\n' "$LAST" "$VER" | sort -V | tail -n 1)" != "$VER" ]; then
      [ -n "$LAST" ] || { echo "Belum ada tag rilis; tulis bagian versi di CHANGELOG.md."; exit 1; }
      VER="${LAST%.*}.$(( ${LAST##*.} + 1 ))"
      # Notes: bullets of batch sections that did not exist at the last release.
      git fetch -q origin tag "v$LAST"
      NOTES="$(awk '
        NR == FNR { if (/^## Batch /) old[$2 " " $3] = 1; next }
        /^## / { take = /^## Batch / && !(($2 " " $3) in old); next }
        take && /^- / && !/^- (Status validasi|CI:|Android CI|Summary|Artefak)/
      ' <(git show "v$LAST:CHANGELOG.md") CHANGELOG.md)"
      NEW_SECTION="## $VER — $(date +%F)"$'\n\n'"${NOTES:-- Pemeliharaan internal.}"$'\n'"- Status validasi: uji perangkat belum dicatat."
      printf '\n%s\n\n' "$NEW_SECTION"
    fi
    read -r -p "Rilis v$VER? (y/N) " ok
    [ "$ok" = "y" ] || exit 0
    if [ -n "$NEW_SECTION" ]; then
      TMP="$(mktemp)"
      { echo "# CHANGELOG"; printf '\n%s\n' "$NEW_SECTION"; tail -n +2 CHANGELOG.md; } > "$TMP"
      cat "$TMP" > CHANGELOG.md && rm -f "$TMP"
      git add CHANGELOG.md && git commit -qm "Rilis $VER: catatan otomatis" && git push -q origin HEAD:main
    fi
    git tag -a "v$VER" -m "JadxDroid $VER" && git push origin "v$VER" ;;
  open) gh repo view --web ;;
  alias)
    grep -q '^jd()' ~/.bashrc 2>/dev/null || printf 'jd() { bash "%s" "$@"; }\n' "$SELF" >> ~/.bashrc
    echo "Buka ulang Termux, lalu ketik: jd st" ;;
  *) echo "Perintah: st log push runs apk report release open alias" ;;
esac
