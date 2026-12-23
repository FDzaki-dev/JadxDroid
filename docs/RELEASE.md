# Rilis

[← README](../README.md)

Versi: `X.Y.Z-android.N` (X.Y.Z = JADX upstream, N = urutan rilis Android).

1. Tambah `## X.Y.Z-android.N — tanggal` di atas rilis sebelumnya pada `CHANGELOG.md`, samakan default `releaseVersion` di `app/build.gradle.kts`.
2. Push ke `main`, pastikan Android CI bersih di halaman Summary.
3. `bash scripts/jd.sh release` (membuat dan mengirim tag).

Workflow *Release* menjalankan detekt, lint (NewApi), build bertanda tangan, verifikasi tanda tangan dan versi, lalu menerbitkan APK, `SHA256SUMS.txt`, dan mapping (`.txt.gz`). Ia tidak menunggu Android CI.

Bila gagal, jangan pakai ulang tag: naikkan N. Uji tanpa publikasi: Actions → Release → Run workflow. Secret wajib: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Rilis otomatis

Push ke `main` yang lulus Android CI dan mengubah kode aplikasi diterbitkan sendiri oleh job `auto-release`. `jd release` hanya cadangan manual. Catatan versi otomatis tersimpan pada commit tag, bukan di `main`.
