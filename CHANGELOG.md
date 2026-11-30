# Changelog

Seluruh perubahan penting pada **Dynamic Beta** didokumentasikan pada halaman ini menggunakan format [Semantic Versioning](https://semver.org/).

## [1.2.1] - 2026-11-30

Rilis **Open Source** resmi pertama **Dynamic Beta** (`versionCode: 3`, `com.dynamicbeta.app`).

### Added
- **Three-Pill Multitasking System**: Tata letak `[ LEFT PILL ]  [ MAIN CENTER ISLAND ]  [ RIGHT PILL ]` dengan Main Center Island terkunci di tengah layar secara matematis, mendukung hingga 3 aktivitas simultan ditambah antrean `ActivityQueue`.
- **Music Island & Live Visuals**: Deteksi audio media aktif melalui `AudioManager.AudioPlaybackCallback`, filter aplikasi musik (`MusicAppFilter`), kontrol `dispatchMediaKeyEvent`, **Live Equalizer** (`30 FPS`, `60 FPS`, `Layar`), **Artwork Glow**, **Vinyl Artwork**, dan **Geser Horizontal** (`Ganti Lagu` / `Ganti Kartu`).
- **Timer, Stopwatch & Alarm Jam Bawaan**: Integrasi `AlarmManager.nextAlarmClock` (`ACTION_NEXT_ALARM_CLOCK_CHANGED`) dan peluncuran `AlarmClock.ACTION_SET_TIMER` ke aplikasi Jam bawaan perangkat.
- **Native System Activity Islands**: Battery & Charging telemetry (`AC`/`USB`/`Wireless`), Bluetooth audio & baterai perangkat, Wi-Fi, Hotspot, VPN, Flashlight (termasuk kontrol level kecerahan Android 13+), Adaptive Brightness, Mode Dering, Do Not Disturb, Mode Pesawat, NFC, USB, Lockscreen cutout-safe animation, dan Penghitung Langkah harian.
- **Always-On Idle Mode**: Kapsul hitam polos `#000000` independen dari ukuran Bubble aktivitas beserta opsi `Hide Idle Automatically`.
- **Engine Kustomisasi & Animasi**: Kustomisasi Bubble shape per kategori, pengaturan 3 Pil, `Text Visibility` per Island (`Default`, `Hide All Text`, `Custom`), Landscape / Gaming Mode, `UniversalAnimationController`, serta `OpeningAnimationOverlay` dengan dukungan Reduced Motion.
- **GitHub In-App Update Checker**: Pemeriksaan rilis stabil melalui `GitHubReleaseService` (`releases/latest`), pengunduhan via `UpdateDownloadManager`, serta verifikasi package name & sertifikat tanda tangan oleh `ApkVerifier`.
- **Open Source Governance & CI/CD**: Lisensi MIT, dokumentasi bilingual (`README.md` & `README.en.md`), `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, serta GitHub Actions (`android-ci.yml` & `release.yml`).

### Changed
- **Model Privasi Minimal Permission**: Arsitektur izin diubah agar seluruh deteksi aktivitas dan media berjalan menggunakan API sistem Android resmi tanpa ketergantungan pada layanan akses notifikasi atau telepon.
- **Lisensi Proyek**: Resmi dirilis sebagai proyek perangkat lunak sumber terbuka di bawah **MIT License**.

### Improved
- **Stabilitas Multitasking & Anti-Duplikasi**: `IslandActivityManager` mencegah duplikasi aktivitas dan menjaga status awal saat pembaruan real-time berlangsung.
- **Cakupan Unit Test**: 30 unit test terverifikasi lulus pada `IslandEngineTest`, `MusicSystemTest`, `PersistentThreePillAndAnimationTest`, `TimeFormatterTest`, dan `UpdateCheckerTest`.

### Fixed
- **Isolasi Sesi Media**: Pemutaran audio yang berakhir hanya membersihkan Music Island tanpa mengganggu aktivitas lain pada tata letak 3 Pil, serta mencegah pemicuan palsu saat membuka aplikasi musik tanpa pemutaran aktif.

### Removed
- **Izin & Layanan Sensitif**: Menghapus ketergantungan pada `NotificationListenerService`, `POST_NOTIFICATIONS`, izin telepon (`READ_PHONE_STATE`, `ANSWER_PHONE_CALLS`, `READ_CALL_LOG`), dan `AccessibilityService`.

---

## Template Rilis Mendatang

```markdown
## [X.Y.Z] - YYYY-MM-DD

### Added
- Fitur baru yang ditambahkan

### Changed
- Perubahan perilaku atau arsitektur yang ada

### Improved
- Peningkatan performa, UI/UX, atau cakupan pengujian

### Fixed
- Perbaikan bug yang telah diverifikasi

### Removed
- Fitur, izin, atau komponen yang dihapus
```
