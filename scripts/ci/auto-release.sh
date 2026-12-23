#!/usr/bin/env bash
# Tags and starts a release when the app itself changed since the latest published one.
# The release notes commit is reachable only from the tag, so main is never pushed by CI.
set -euo pipefail
APP_PATHS=(app jadx-engine third_party gradle/libs.versions.toml)

skip() { echo "Tidak dirilis: $1" | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"; exit 0; }

# A newer push supersedes this run; its own run releases everything.
[ "$(git ls-remote origin refs/heads/main | cut -f1)" = "$(git rev-parse HEAD)" ] || skip "sudah ada commit lebih baru di main."

BASE="$(gh release view --json tagName --jq .tagName)"
git fetch -q origin tag "$BASE"
git diff --quiet "$BASE" HEAD -- "${APP_PATHS[@]}" && skip "kode aplikasi tidak berubah sejak $BASE."

TAGS="$(git ls-remote --tags --refs origin 'v*-android.*' | sed 's#.*refs/tags/v##' | sort -V)"
LAST="$(tail -n 1 <<< "$TAGS")"
VER="$(grep -m1 -oE '^## [0-9]+\.[0-9]+\.[0-9]+-android\.[0-9]+' CHANGELOG.md | cut -c4- || true)"
if [ -z "$VER" ] || grep -qxF "$VER" <<< "$TAGS" || [ "$(printf '%s\n%s\n' "$LAST" "$VER" | sort -V | tail -n 1)" != "$VER" ]; then
  VER="${LAST%.*}.$(( ${LAST##*.} + 1 ))"
  NOTES="$(awk '
    NR == FNR { if (/^## Batch /) old[$2 " " $3] = 1; next }
    /^## / { take = /^## Batch / && !(($2 " " $3) in old); next }
    take && /^- / && !/^- (Status validasi|CI:|Android CI|Summary|Artefak)/
  ' <(git show "$BASE:CHANGELOG.md") CHANGELOG.md)"
  TMP="$(mktemp)"
  {
    printf '# CHANGELOG\n\n## %s — %s\n\n%s\n' "$VER" "$(date +%F)" "${NOTES:-- Perbaikan internal aplikasi.}"
    printf -- '- Status validasi: kompilasi, lint, dan detekt lulus di CI; uji perangkat belum.\n'
    tail -n +2 CHANGELOG.md
  } > "$TMP"
  cat "$TMP" > CHANGELOG.md
  rm -f "$TMP"
  git -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" \
    commit -qm "Rilis $VER: catatan otomatis" CHANGELOG.md
fi

git tag "v$VER"
git push -q origin "v$VER"
# A tag pushed with the workflow token does not trigger workflows, so the release is started explicitly.
gh workflow run release.yml --ref "v$VER" -f version="$VER" -f publish=true
echo "Rilis v$VER dimulai (lihat workflow Release)." | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
