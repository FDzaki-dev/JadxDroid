# PROJECT_STATE — JadxDroid

## [RESUME POINT]
[Batch v19: restrukturisasi dokumentasi, shortcut, ringkasan CI dilipat] -> [VERIFIED lokal: bash -n dan simulasi skrip laporan; NOT VERIFIED: run GitHub Actions] -> [Push, cek halaman Summary Android CI]
[Batch v18, belum selesai: OOM beruntun, dekompilasi per proses (versi 1.5.6-android.13)] -> [NOT VERIFIED: build, lint, detekt, uji perangkat belum tercatat] -> [Uji ulang APK yang sama, baca JADXDROID-NOTES.txt; kandidat: SPLIT_HEAP_RATIO, resume dari kelas selesai]

Commit message batch: Batch v19: rapikan repo, shortcut, ringkasan CI dilipat

## Fakta proyek
- Modul: `:app`, `:jadx-engine`; JADX asli di `third_party/jadx/` (tidak diubah).
- minSdk 31; applicationId, signing, dan versi tidak berubah di v19.
- BRANDING_NAME = TERMUX_ROOT = JadxDroid.
- Bump upstream: ganti `third_party/jadx`, lalu diff ulang semua override.
- Riwayat v1–v18: `docs/archive/PROJECT_STATE_v1-v18.md`. Rilis: `docs/RELEASE.md`.
