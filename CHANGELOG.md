# Changelog

Seluruh perubahan penting pada **Dynamic Beta** didokumentasikan pada halaman ini menggunakan format [Semantic Versioning](https://semver.org/) (`MAJOR.MINOR.PATCH`).

## [1.0.0] - 2026-11-29

Rilis publik perdana **Dynamic Beta** (`versionCode: 1`, `com.dynamicbeta.app`).

### Added
- **Always-On Idle Mode**: Kapsul hitam pekat `#000000` permanen saat tidak ada aktivitas.
- **Lockscreen Mode**: Indikator gembok tertutup pada layar kunci dan animasi gembok terbuka saat perangkat dibuka dengan fallback aman pada Android 8–16.
- **Music Island**: Tampilan 5 elemen (album cover, tombol Play/Pause, waktu berjalan, total durasi, dan progress bar real-time) melalui `MediaSessionManager`.
- **Split Notification Bubble**: Bulatan ikon aplikasi di samping Music Island saat notifikasi masuk tanpa menggantikan kontrol musik.
- **Notification Island**: Dukungan 3 gaya tampilan (`Card`, `Pill`, `Icon`), antrean multi-notifikasi, filter per aplikasi, privasi lockscreen, dan opsi manajemen notifikasi duplikat.
- **Timer & Alarm Jam Bawaan**: Deteksi aktivitas Timer dan Alarm langsung dari aplikasi Jam bawaan perangkat melalui `NotificationListenerService`.
- **Phone Call Island**: Tampilan Incoming Call (foto/inisial kontak dan tombol Terima/Tolak) serta Active Call ringkas dengan durasi real-time.
- **Battery & Bluetooth Island**: Indikator pengisian daya (USB/AC/Wireless), baterai penuh, baterai lemah, persentase baterai, serta status koneksi perangkat audio Bluetooth.
- **Landscape & Gaming Mode**: Penyesuaian posisi kapsul saat layar landscape dan mode ringkas tanpa ekspansi otomatis saat bermain game.
- **5 Halaman Pengaturan & Kontrol**: `Home`, `Fitur`, `Tampilan`, `Notif`, dan `Pengaturan` berbasis Jetpack Compose.

### Improved
- **Optimasi Performa & Ukuran APK**: Kompilasi R8 full minification dan resource shrinking menghasilkan ukuran APK rilis sebesar `1,55 MB` (`1.629.042` byte).
- **Efisiensi Daya & Memori**: Zero polling saat idle, cache ikon aplikasi (`LruCache`), dan penghentian ticker progres saat media dijeda.
