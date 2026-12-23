<div align="center">

# JadxDroid

**Dekompiler APK / DEX / JAR berbasis [JADX](https://github.com/skylot/jadx) 1.5.6, langsung di Android 12+**

[⬇️ Unduh](../../releases/latest) · [⚙️ Actions](../../actions) · [📚 Dokumentasi](docs/README.md) · [⚡ Shortcut](docs/SHORTCUTS.md) · [📝 Changelog](CHANGELOG.md) · [🐞 Lapor bug](../../issues/new/choose)

</div>

## Cara pakai

1. Buka aplikasi, pilih file `.apk` / `.dex` / `.jar` / `.class`.
2. Proses berjalan di background (foreground service).
3. Hasil: `Documents/JadxDroid/<nama>_<waktu>.zip`. Log kegagalan: `Documents/JadxDroid/logs`.

<details>
<summary><b>Struktur repo</b></summary>

| Folder | Isi |
|---|---|
| `app/` | UI Compose, WorkManager, ekspor ZIP, update |
| `jadx-engine/` | JADX sebagai library Android + override |
| `third_party/jadx/` | JADX asli, tidak diubah |
| `scripts/` | shortcut dan pembuat laporan CI |
| `docs/` | dokumentasi |

</details>

<details>
<summary><b>Shortcut cepat</b></summary>

```bash
bash scripts/jd.sh st      # status
bash scripts/jd.sh runs    # run Actions
bash scripts/jd.sh apk     # unduh APK
bash scripts/jd.sh report  # unduh laporan CI
```

Selengkapnya di [docs/SHORTCUTS.md](docs/SHORTCUTS.md).

</details>

## Lisensi

JADX upstream berlisensi Apache-2.0: lihat [`LICENSE`](third_party/jadx/LICENSE) dan [`NOTICE`](third_party/jadx/NOTICE).
