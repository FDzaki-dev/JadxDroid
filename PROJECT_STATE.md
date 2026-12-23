# PROJECT_STATE — JadxDroid

## [RESUME POINT]
[Batch v22: label artefak laporan + summary LULUS/GAGAL] -> [VERIFIED: run19 v21 compile/lint/detekt sukses; lokal simulasi v22; NOT VERIFIED: run v22] -> [Push, cek nama artefak dan Summary]
[Batch v21: Android CI fan-out/fan-in] -> [VERIFIED lokal: parse YAML, simulasi laporan; NOT VERIFIED: run GitHub Actions] -> [Push, cek 4 job + report]
[Batch v20: akselerasi workflow CI] -> [VERIFIED lokal: parse YAML; NOT VERIFIED: run GitHub Actions] -> [Push, cek ketiga workflow dan bandingkan durasi]
Alasan 4 file: 3 workflow + gradle.properties diminta dipercepat bersama.
[Batch v19: restrukturisasi dokumentasi, shortcut, ringkasan CI dilipat] -> [VERIFIED lokal: bash -n dan simulasi skrip laporan; NOT VERIFIED: run GitHub Actions] -> [Push, cek halaman Summary Android CI]
[Batch v18, belum selesai: OOM beruntun, dekompilasi per proses (versi 1.5.6-android.13)] -> [NOT VERIFIED: build, lint, detekt, uji perangkat belum tercatat] -> [Uji ulang APK yang sama, baca JADXDROID-NOTES.txt; kandidat: SPLIT_HEAP_RATIO, resume dari kelas selesai]

Commit message batch: Batch v22: label laporan disingkat, summary LULUS/GAGAL

## Fakta proyek
- Modul: `:app`, `:jadx-engine`; JADX asli di `third_party/jadx/` (tidak diubah).
- minSdk 31; applicationId, signing, dan versi tidak berubah di v19.
- BRANDING_NAME = TERMUX_ROOT = JadxDroid.
- Bump upstream: ganti `third_party/jadx`, lalu diff ulang semua override.
- Riwayat v1–v18: `docs/archive/PROJECT_STATE_v1-v18.md`. Rilis: `docs/RELEASE.md`.
