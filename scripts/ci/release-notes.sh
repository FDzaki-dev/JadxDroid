#!/usr/bin/env bash
# Usage: release-notes.sh <version> <asset-dir>. Prints the GitHub Release body to stdout.
# Everything above the first "---" is what the in-app updater shows, so it stays plain Markdown without HTML.
set -euo pipefail
VERSION="$1"
DIR="$2"
REPO="${GITHUB_REPOSITORY:-FDzaki-dev/JadxDroid}"
BASE="https://github.com/$REPO/releases/download/v$VERSION"

NOTES="$(awk -v h="## $VERSION" '
  $0 == h || index($0, h " ") == 1 { found = 1; next }
  found && /^## / { exit }
  found { print }
' CHANGELOG.md)"
if ! grep -q '[^[:space:]]' <<< "$NOTES"; then
  echo "CHANGELOG.md tidak punya bagian '## $VERSION'. Tambahkan dulu, lalu buat versi baru." >&2
  exit 1
fi

fold() { printf '<details>\n<summary><b>%s</b></summary>\n\n' "$1"; }
end() { printf '\n</details>\n\n'; }

# Highlights: the first sentence of each bullet.
awk '/^- / && !/^- Status validasi/ { i = index($0, ". "); print (i ? substr($0, 1, i) : $0) }' <<< "$NOTES"
printf '\n---\n\n'
fold "📋 Detail perubahan"
printf '%s\n' "$NOTES"
end
fold "📦 Unduhan"
printf '| Berkas | Ukuran | Kegunaan |\n|---|---|---|\n'
for path in "$DIR"/*; do
  name="${path##*/}"
  case "$name" in
    *.apk) use="Pasang di Android 12+" ;;
    *mapping*) use="Membaca stack trace rilis (developer)" ;;
    SHA256SUMS.txt) use="Cek keaslian unduhan" ;;
    *) continue ;;
  esac
  printf '| [%s](%s/%s) | %s | %s |\n' "$name" "$BASE" "$name" "$(du -h "$path" | cut -f1)" "$use"
done
end
fold "🔐 Verifikasi"
printf 'Jalankan `sha256sum -c SHA256SUMS.txt` di folder unduhan.\n\n```text\n'
cat "$DIR/SHA256SUMS.txt"
printf '```\n'
end
