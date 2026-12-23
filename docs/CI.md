# CI dan artifact

[← README](../README.md)

GitHub Release dan GitHub Artifact itu terpisah. Release (halaman rilis dari tag) berisi APK bertanda tangan, `SHA256SUMS.txt`, dan file mapping. Artifact (hasil run Actions) hanya 2 jalur:
1. `apk-JadxDroid-<sha7>-run<N>` — APK debug + release (7 hari), dibuat workflow *Android APK* (`android-apk.yml`) tanpa lint, detekt, atau laporan, jadi tidak menunggu keduanya. Dry-run Release memakai `apk-JadxDroid-<versi>-dryrun-run<N>`.
2. `JD_report_batch<B>_run<N>` — laporan untuk Claude (7 hari), dibuat workflow *Android CI* (`android-ci.yml`: lint, detekt, build, laporan). `JD_report_batch<B>_run<N>.txt` selalu ada; bila ada langkah gagal, ikut `log/` (log tiap langkah) dan `laporan-tool/` (detekt, lint). Halaman run (Summary) Android CI hanya menampilkan LULUS/GAGAL validasi compile; untuk run Release yang gagal juga ada perintah Termux `gh run download`. Berkas yang dibagikan untuk analisis cukup file `.txt` itu.
Kedua workflow berjalan paralel pada setiap push ke `main`. Nomor `run<N>` dihitung per workflow, jadi pasangan APK dan laporan dikenali dari commit run. Rilis yang sukses tidak membuat artifact.
