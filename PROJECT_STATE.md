# PROJECT_STATE — JadxDroid

## [RESUME POINT]
[BUG: Release android.15 gagal, Maven Central 429] -> [v32: retry ditambahkan; NOT VERIFIED di Actions] -> [Re-run failed jobs Release #15]
[Batch v31: pesan rate limit] -> [VERIFIED: android.14 terpasang dari rilis otomatis; NOT VERIFIED: compile v31] -> [Push, cek auto-release android.15]
[Batch v30: rilis otomatis] -> [VERIFIED: simulasi git lokal; NOT VERIFIED: di GitHub Actions] -> [Push, cek job auto-release dan workflow Release]
[Batch v29: jd release menaikkan versi otomatis] -> [VERIFIED: simulasi git lokal; NOT VERIFIED: di Termux, workflow Release] -> [Push, jd release]
[Rilis 1.5.6-android.14] -> [VERIFIED: run25 v27 compile/lint/detekt LULUS; NOT VERIFIED: workflow Release, uji perangkat] -> [Push, jd release, update dari aplikasi]
[Batch v27: pesan gagal update] -> [NOT VERIFIED: compile, lint, uji perangkat] -> [Push, cek CI, pasang APK release]
[Batch v26: warning PluralsCandidate] -> [VERIFIED: run22 v24 compile/lint/detekt LULUS; NOT VERIFIED: run v26, uji perangkat UI] -> [Push, pasang APK release, cek UI]
[Batch v25: halaman rilis lipat] -> [VERIFIED lokal: render catatan rilis; NOT VERIFIED: workflow Release] -> [Uji coba manual Release, lalu tag versi baru]
[Batch v24: summary detail + UI baru] -> [VERIFIED lokal: simulasi summary; NOT VERIFIED: compile, lint, detekt, uji perangkat] -> [Push, cek Summary, pasang APK, coba Bagikan ZIP]
Alasan banyak file: refactor UI + detail summary diminta sekaligus; tema kini terang statis (dark mode dihapus).
[Batch v23: summary per alat, summary Gradle dimatikan] -> [VERIFIED: run20 v22 LULUS; lokal simulasi v23; NOT VERIFIED: run v23] -> [Push, cek Summary]
Alasan 4 file: summary Gradle diatur di 3 workflow + tabel di collect-report.sh.
[Batch v22: label artefak laporan + summary LULUS/GAGAL] -> [VERIFIED: run19 v21 compile/lint/detekt sukses; lokal simulasi v22; NOT VERIFIED: run v22] -> [Push, cek nama artefak dan Summary]
[Batch v21: Android CI fan-out/fan-in] -> [VERIFIED lokal: parse YAML, simulasi laporan; NOT VERIFIED: run GitHub Actions] -> [Push, cek 4 job + report]
[Batch v20: akselerasi workflow CI] -> [VERIFIED lokal: parse YAML; NOT VERIFIED: run GitHub Actions] -> [Push, cek ketiga workflow dan bandingkan durasi]
Alasan 4 file: 3 workflow + gradle.properties diminta dipercepat bersama.
[Batch v19: restrukturisasi dokumentasi, shortcut, ringkasan CI dilipat] -> [VERIFIED lokal: bash -n dan simulasi skrip laporan; NOT VERIFIED: run GitHub Actions] -> [Push, cek halaman Summary Android CI]
[Batch v18, belum selesai: OOM beruntun, dekompilasi per proses (versi 1.5.6-android.13)] -> [NOT VERIFIED: build, lint, detekt, uji perangkat belum tercatat] -> [Uji ulang APK yang sama, baca JADXDROID-NOTES.txt; kandidat: SPLIT_HEAP_RATIO, resume dari kelas selesai]

Commit message batch: Batch v32: Release ulangi unduhan yang ditolak

## Fakta proyek
- Modul: `:app`, `:jadx-engine`; JADX asli di `third_party/jadx/` (tidak diubah).
- minSdk 31; applicationId, signing, dan versi tidak berubah di v19.
- BRANDING_NAME = TERMUX_ROOT = JadxDroid.
- Bump upstream: ganti `third_party/jadx`, lalu diff ulang semua override.
- Riwayat v1–v18: `docs/archive/PROJECT_STATE_v1-v18.md`. Rilis: `docs/RELEASE.md`.
