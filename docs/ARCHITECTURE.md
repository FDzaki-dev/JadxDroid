# Arsitektur

[← README](../README.md)

## Struktur
- `app/` — UI Compose, WorkManager, ekspor ZIP, crash logger.
- `jadx-engine/` — sumber JADX upstream di-compile sebagai library Android (`src/overrides/java` = file yang diganti).
- `third_party/jadx/` — JADX 1.5.6 asli, tidak diubah.
- `scripts/ci/` — pembuat laporan untuk Claude (`laporan-<ID>.txt`).
- `docs/` — dokumentasi; `docs/archive/` = riwayat.
- `scripts/jd.sh` — shortcut harian.

## APK besar
Heap Java aplikasi dibatasi sistem (±512 MB di banyak perangkat). DEX dipetakan ke memori native; untuk APK yang DEX-nya sangat besar atau setelah `OutOfMemoryError`, aplikasi otomatis memakai mode per-DEX (satu `classesN.dex` per pass). Hasilnya tetap berupa satu ZIP, dengan catatan mode di `JADXDROID-NOTES.txt`.

## Performa saat dekompilasi
- Thread worker JADX berjalan di prioritas nice 9: UI tetap lancar, tetapi worker masih boleh memakai semua core.
- JADX memakai `SimpleCodeWriter` dan `EmptyUsageInfoCache` (sama seperti JADX CLI): tanpa metadata GUI dan tanpa graf usage yang menetap di heap.
- Progres ke WorkManager maksimal 1 tulis per detik (hanya saat persen berubah).
- Dekompilasi berjalan di proses `:jadx` (`JadxService`, diikat oleh `DecompileWorker` lewat `RemoteDecompiler`): GC dan CPU-nya terpisah dari UI, prioritas semua thread-nya di bawah UI, dan prosesnya berakhir saat selesai atau dibatalkan. Bila proses tidak bisa dijalankan, `DecompileWorker` memakai jalur lama di proses utama.
- Setiap langkah dekompilasi berjalan di proses sendiri: mode utuh di `:jadx`; bila kehabisan memori atau prosesnya mati, per-DEX di `:jadx2` (`JadxFallbackService`) dengan kegagalan sebelumnya ikut dikirim. Proses selalu berakhir saat klien melepas ikatan, jadi heap tiap langkah bersih.
- Persisten di background: foreground service dataSync (WorkManager) + wake lock 6 jam + permintaan pengecualian optimasi baterai (sekali per peluncuran) + pengulangan otomatis (maks 2) bila proses `:jadx` dimatikan sistem. Worker `:jadx` berprioritas foreground; `MemoryGuard` hanya melepas kelas bila heap hidup (diukur setelah GC paksa berselang 3 detik) di atas 55%.
- Jumlah thread JADX: maks 3 (heap <= 640 MB) atau 4; `MemoryGuard` menahan kelas berikutnya sebentar saat heap > 85% dan ada generate lain yang berjalan.
- Kontrol memori (`jadx.android.MemoryGuard`): saat heap melewati 60%, kelas yang sudah selesai dibuat dan dimuat ulang hanya sebagai dependensi dilepas lagi. Bila `OutOfMemoryError` tetap terjadi, worker dihentikan total, lalu diulang mode hemat memori (1 thread), lalu per-DEX.
- Ekspor ZIP memakai kompresi tercepat dan buffer 256 KiB; untuk menukar ukuran arsip dengan kecepatan, ubah level di `Storage.exportZip`.

## Tab Update
Tab Update memeriksa rilis terbaru repo ini lewat GitHub Releases saat dibuka. Selama memuat dan mengunduh, kartu snapshot rilis menampilkan versi terpasang, versi terbaru, tanggal, ukuran, dan catatan rilis. APK diunduh lewat stream Okio berbuffer di WorkManager, SHA-256 dihitung saat menulis lalu dicocokkan dengan `SHA256SUMS.txt`, dan dipasang lewat PackageInstaller dengan konfirmasi sistem. Hanya APK rilis bertanda tangan sama yang bisa menimpa; build debug dari artifact CI akan ditolak sistem dengan pesan mentah. Kode ada di `update/` (data) dan `ui/UpdateScreen.kt` (tampilan).
