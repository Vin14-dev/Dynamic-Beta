<div align="center">

<a href="assets/dynamic-beta-animated.svg">
  <img src="assets/dynamic-beta-animated.svg" alt="Dynamic Beta — Modern Android Dynamic Island" width="100%" />
</a>

<sub>
  <a href="assets/dynamic-beta-animated.gif">GIF Preview</a> ·
  <a href="assets/dynamic-beta-static.svg">Static SVG</a>
</sub>

<br/><br/>

<img src="assets/logo.svg" alt="Dynamic Beta Logo" width="88" height="88" />

<h1>Dynamic Beta</h1>

<p><strong>Modern Android Dynamic Island dengan Multitasking 3 Pil &amp; Privasi Minimal Permission</strong></p>

<p>
  <a href="README.md"><img src="https://img.shields.io/badge/Bahasa_Indonesia-Utama-168BFF?style=for-the-badge" alt="Bahasa Indonesia" /></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/English-Documentation-17191C?style=for-the-badge" alt="English Documentation" /></a>
</p>

<p>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><img src="https://img.shields.io/github/v/release/Vin14-dev/Dynamic-Beta?style=for-the-badge&color=168BFF&labelColor=0B0D12&label=Release" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26--35)-24C866?style=for-the-badge&labelColor=0B0D12&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-100%25_Native-7F52FF?style=for-the-badge&labelColor=0B0D12&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-32ADE6?style=for-the-badge&labelColor=0B0D12&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
</p>

<p>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/stargazers"><img src="https://img.shields.io/github/stars/Vin14-dev/Dynamic-Beta?style=flat-square&color=168BFF&labelColor=0B0D12" alt="GitHub Stars" /></a>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/network/members"><img src="https://img.shields.io/github/forks/Vin14-dev/Dynamic-Beta?style=flat-square&color=32ADE6&labelColor=0B0D12" alt="GitHub Forks" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Vin14-dev/Dynamic-Beta?style=flat-square&color=24C866&labelColor=0B0D12" alt="MIT License" /></a>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/actions/workflows/android-ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/Vin14-dev/Dynamic-Beta/android-ci.yml?style=flat-square&label=Android%20CI&labelColor=0B0D12" alt="Android CI" /></a>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases"><img src="https://img.shields.io/github/downloads/Vin14-dev/Dynamic-Beta/total?style=flat-square&color=168BFF&label=Downloads&labelColor=0B0D12" alt="Total Downloads" /></a>
</p>

<br/>

<p>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest">
    <img src="https://img.shields.io/badge/Download_Latest_APK-v1.2.1_(1.78_MB)-168BFF?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
  </a>
</p>

<p>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><strong>Latest APK</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases"><strong>All Releases</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/tree/main/app/src/main/java/com/dynamicbeta/app"><strong>Source Code</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="README.en.md"><strong>English Docs</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="CHANGELOG.md"><strong>Changelog</strong></a>
</p>

</div>

---

## Project Introduction

**Dynamic Beta** adalah aplikasi Dynamic Island native Android yang dibangun sepenuhnya dengan **Kotlin** dan **Jetpack Compose (Material 3)**. Dirancang untuk menghadirkan kapsul interaktif di sekitar kamera depan (*punch-hole* / *notch*) dengan arsitektur **Multitasking 3 Pil** yang presisi, animasi fluida, serta prinsip privasi ketat tanpa `NotificationListenerService`, tanpa izin telepon, dan tanpa `AccessibilityService`.

## About Dynamic Beta

Berbeda dari implementasi overlay konvensional yang meminta izin akses penuh terhadap notifikasi atau aksesibilitas layar, **Dynamic Beta v1.2.1** memanfaatkan API sistem resmi Android untuk mendeteksi pemutaran audio, alarm sistem, status daya, jaringan, perangkat Bluetooth, dan sensor perangkat keras secara efisien.

| Atribut Proyek | Informasi Terverifikasi |
|---|---|
| **Nama Aplikasi** | Dynamic Beta |
| **Package Name** | `com.dynamicbeta.app` |
| **Versi Saat Ini** | `v1.2.1` (`versionCode: 3`) |
| **Platform & SDK** | Android 8.0 Oreo (`API 26`) &ndash; Android 15 (`API 35`) |
| **Bahasa & UI** | 100% Kotlin Native + Jetpack Compose (Material 3) |
| **Arsitektur** | MVVM + Clean Architecture + StateFlow + Coroutines + DataStore |
| **Lisensi** | [MIT License](LICENSE) |

---

## Main Features

- **Three-Pill Multitasking System**: Menjalankan hingga 3 aktivitas serentak (`Left Pill`, `Main Center Island`, `Right Pill`) ditambah antrean `ActivityQueue`.
- **Music Island**: Deteksi pemutaran audio aktif, kontrol native (`Play`/`Pause`/`Next`/`Previous`), **Live Equalizer** (`30 FPS` / `60 FPS` / `Layar`), **Artwork Glow**, **Vinyl Artwork**, dan **Geser Horizontal**.
- **Timer, Stopwatch & Alarm Jam Bawaan**: Terhubung langsung ke aplikasi Jam bawaan perangkat melalui `AlarmManager` dan `AlarmClock`.
- **Native System Activity Islands**: Battery & Charging telemetry, Bluetooth audio, Wi-Fi, Hotspot, VPN, Flashlight (termasuk kontrol intensitas Android 13+), Brightness, Ring Mode, DND, Airplane Mode, NFC, USB, dan Step Counter.
- **Always-On Idle & Lockscreen**: Kapsul hitam pekat `#000000` dengan opsi *Auto-Hide Idle* serta indikator gembok layar kunci yang aman di area *cutout*.
- **Full Customization & Live Preview**: Pengaturan independen per kategori Bubble, visibilitas teks per Island, perilaku *Landscape* & *Gaming Mode*, serta *Animation Engine* yang terlihat langsung tanpa restart.
- **GitHub In-App Update Checker**: Pembaruan langsung dari GitHub Releases disertai verifikasi package dan tanda tangan sertifikat APK (`ApkVerifier`).

---

## Detailed Feature Descriptions

<details>
<summary><strong>1. Music Island, Live Equalizer &amp; Smart Media Filter</strong></summary>

- **Audio Session Detection**: Menggunakan `AudioManager.AudioPlaybackCallback` dan `MediaSessionManager` untuk mendeteksi pemutaran media aktif tanpa memicu kapsul saat aplikasi hanya dibuka tanpa audio.
- **Smart App Filtering (`MusicAppFilter`)**: Menyaring pemutar video pendek seperti TikTok, YouTube, dan YouTube Shorts agar Music Island berfokus pada aplikasi musik dan audio.
- **Visual &amp; Gesture Controls**: Mendukung **Live Equalizer** dengan pemilihan refresh rate (`30 FPS`, `60 FPS`, atau `Layar`), **Artwork Glow**, mode **Vinyl Artwork** berputar, dan **Geser Horizontal** (`Ganti Lagu` atau `Ganti Kartu`).

</details>

<details>
<summary><strong>2. System Clock Timer, Stopwatch &amp; Alarm</strong></summary>

- Menggunakan `AlarmManager.nextAlarmClock` (`ACTION_NEXT_ALARM_CLOCK_CHANGED`) untuk membaca jadwal alarm bawaan sistem secara real-time.
- Meluncurkan `AlarmClock.ACTION_SET_TIMER` langsung ke aplikasi Jam bawaan tanpa membuat layanan alarm internal duplikat.

</details>

<details>
<summary><strong>3. Telemetry Daya, Jaringan &amp; Perangkat Keras</strong></summary>

- **Battery Island**: Menampilkan persentase daya, sumber pengisian (`AC`, `USB`, `Wireless`), arus (mA), dan daya (W).
- **Bluetooth &amp; Connectivity**: Status koneksi perangkat audio Bluetooth beserta persentase baterai perangkat, serta status cepat Wi-Fi, Hotspot, dan VPN.
- **Hardware Events**: Pengaturan senter (`CameraManager` dengan dukungan level kecerahan API 33+), Adaptive Brightness, Mode Dering, Do Not Disturb, Mode Pesawat, NFC, koneksi USB, dan penghitung langkah harian (`TYPE_STEP_COUNTER`).

</details>

<details>
<summary><strong>4. GitHub In-App Updater &amp; ApkVerifier</strong></summary>

- Memeriksa rilis stabil dari `https://api.github.com/repos/Vin14-dev/Dynamic-Beta/releases/latest` melalui `GitHubReleaseService` (`WorkManager` atau pemeriksaan manual).
- Mengunduh APK dengan `UpdateDownloadManager`, lalu memvalidasi package `com.dynamicbeta.app` serta kecocokan SHA-256 sertifikat penandatanganan melalui `ApkVerifier` sebelum menyerahkan ke Android Package Installer lewat `FileProvider`.

</details>

---

## Screenshots Gallery

Tangkapan layar asli langsung dari perangkat fisik yang menjalankan **Dynamic Beta v1.2.1**:

<div align="center">
<table>
  <tr>
    <td align="center" width="25%">
      <img src="screenshots/home.jpg" alt="Halaman Home Dynamic Beta" width="100%" /><br/>
      <sub><strong>Home</strong><br/>Status layanan, pratinjau langsung, &amp; tombol demo 3 Pil</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/features.jpg" alt="Halaman Fitur Dynamic Beta" width="100%" /><br/>
      <sub><strong>Fitur</strong><br/>Music Island, Live Equalizer, Glow, Vinyl &amp; gestur</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/appearance.jpg" alt="Halaman Tampilan Dynamic Beta" width="100%" /><br/>
      <sub><strong>Tampilan</strong><br/>Live preview Portrait/Landscape, Bubble, 3 Pil &amp; ukuran</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/settings.jpg" alt="Halaman Pengaturan Dynamic Beta" width="100%" /><br/>
      <sub><strong>Pengaturan</strong><br/>Izin minimal (2/2 inti), Always-On &amp; Lockscreen</sub>
    </td>
  </tr>
</table>
</div>

---

## Dynamic Island System

<div align="center">
  <img src="assets/dynamic-beta-banner.svg" alt="Dynamic Beta Three-Pill Architecture" width="100%" />
</div>

<br/>

Inti tampilan dikelola oleh [`IslandEngine`](app/src/main/java/com/dynamicbeta/app/island/IslandEngine.kt), [`ActivityPriorityManager`](app/src/main/java/com/dynamicbeta/app/island/ActivityPriorityManager.kt), dan [`IslandActivityManager`](app/src/main/java/com/dynamicbeta/app/island/IslandActivityManager.kt) menggunakan alur reaktif `StateFlow`:

1. **Event Capture**: Controller fitur (`Battery`, `Bluetooth`, `Music`, `Network`, `Alarm`, `Timer`, `Flashlight`, `NFC`, `Lockscreen`) menerbitkan aktivitas ke `IslandEngine`.
2. **Priority &amp; Deduplication**: `IslandActivityManager` mencegah duplikasi aktivitas berdasarkan tipe serta menjaga `startTime` saat pembaruan berlangsung.
3. **Layout Projection**: [`PortraitLayout`](app/src/main/java/com/dynamicbeta/app/island/PortraitLayout.kt) dan [`LandscapeLayout`](app/src/main/java/com/dynamicbeta/app/island/LandscapeLayout.kt) merender status kapsul (`COMPACT`, `EXPANDED`, atau `BRIEF_IDLE`) secara presisi di sekitar kamera depan.

---

## Multi-Pill System

Sistem **3 Pil** membagi layar atas secara simetris menjadi tiga slot aktif:

```text
[ LEFT PILL ]    [ MAIN CENTER ISLAND ]    [ RIGHT PILL ]
   Rank #3          Primary Activity          Rank #2
```

- **Center-Anchored Geometry**: Main Center Island selalu terkunci matematis di titik tengah horizontal layar sehingga tidak bergeser saat pil samping muncul atau menghilang.
- **Overflow Promotion (`ActivityQueue`)**: Ketika lebih dari 3 aktivitas aktif secara bersamaan (misalnya Music + Hotspot + Bluetooth + Charging), aktivitas ke-4 masuk ke `ActivityQueue` dan otomatis dipromosikan saat salah satu slot selesai.
- **Interactive Slot Swap**: Mengetuk pil kiri atau kanan langsung memfokuskan aktivitas tersebut ke tengah untuk interaksi cepat.

---

## Music Island

- **Smart Playback Lifecycle**: Hanya aktif ketika pemutaran audio benar-benar berjalan (`PLAYING` / `PAUSED`), menghindari tampilan palsu saat aplikasi pemutar sekadar dibuka.
- **Artwork Priority Pipeline (`MusicArtworkLoader`)**: Mengambil sampul album secara berurutan dari `ART` &rarr; `ALBUM_ART` &rarr; `DISPLAY_ICON` &rarr; `URI` &rarr; ikon fallback aplikasi.
- **Customization**: Mendukung pengaturan lebar/tinggi Bubble terpisah, **Live Equalizer** (`30 FPS`, `60 FPS`, `Layar`), **Artwork Glow**, **Vinyl Artwork**, serta pilihan **Geser Horizontal** (`Ganti Lagu` atau `Ganti Kartu`).

---

## Always-On System

- **Pure Black Capsule (`#000000`)**: Saat tidak ada aktivitas, kapsul tampil sebagai pil hitam pekat minimalis yang menyatu dengan *punch-hole* kamera.
- **Independent Sizing**: Dimensi Always-On Idle terpisah sepenuhnya dari ukuran Bubble aktivitas (`Music`, `Timer`, `Alarm`, `Compact`).
- **Hide Idle Automatically**: Pengaturan jeda otomatis untuk menyembunyikan kapsul saat benar-benar idle, atau menahannya selalu aktif (*Mati / Selalu Tampil*).
- **Lockscreen Mode**: Menampilkan indikator gembok pada layar kunci dan animasi membuka gembok saat pengguna membuka perangkat, tetap berfungsi meski Music Island sedang aktif.

---

## Customization

Seluruh pengaturan tersimpan secara lokal melalui `DataStore Preferences` dan langsung terlihat pada **Live Dynamic Island Preview**:

- **Always-On**: Offset X/Y, lebar, tinggi, sudut lengkung, dan mode border.
- **Bubble**: Konfigurasi dimensi independen per kategori aktivitas (`Music`, `Timer`, `Alarm`, `Compact`, dll.).
- **3 Pil**: Pengaktifan dan perilaku tata letak multitasking samping.
- **Text Visibility**: Pengaturan tampilan teks independen per target Island (`Default`, `Hide All Text`, `Custom`).
- **Landscape &amp; Gaming Mode**: Memosisikan kapsul ke sisi kiri/kanan atas saat orientasi horizontal dan menahan ekspansi otomatis saat bermain game.

---

## Animation System

Seluruh transisi dikendalikan oleh [`UniversalAnimationController`](app/src/main/java/com/dynamicbeta/app/core/animation/UniversalAnimationController.kt) dan [`IslandAnimationSpecs`](app/src/main/java/com/dynamicbeta/app/core/animation/IslandAnimationSpecs.kt):

- **Kurva Easing Kustom**: `FluidOutEasing` (`CubicBezierEasing(0.20f, 0.88f, 0.24f, 1.0f)`) untuk ekspansi alami dan `SmoothCollapseEasing` (`CubicBezierEasing(0.32f, 0.0f, 0.20f, 1.0f)`) untuk kontraksi halus.
- **Parameter Terkalibrasi**: Pengaturan *Expand Style*, *Elasticity*, kecepatan animasi, dan intensitas gerak.
- **Opening Animation**: [`OpeningAnimationOverlay`](app/src/main/java/com/dynamicbeta/app/presentation/splash/OpeningAnimation.kt) menampilkan metamorfosis titik pusat menjadi kapsul identitas Dynamic Beta.
- **Reduced Motion &amp; Battery Saver**: Otomatis menyederhanakan animasi saat opsi *Reduce Effects* aktif, skala animator sistem `<= 0.05f`, atau *Battery Saver* menyala.

---

## Android System Integrations

| Komponen Integrasi | Implementasi Resmi Android |
|---|---|
| **Overlay Rendering** | `WindowManager` (`TYPE_APPLICATION_OVERLAY`) pada [`IslandOverlayService`](app/src/main/java/com/dynamicbeta/app/service/IslandOverlayService.kt) dengan `foregroundServiceType="specialUse"` |
| **Quick Settings Tile** | [`IslandTileService`](app/src/main/java/com/dynamicbeta/app/service/IslandTileService.kt) untuk menyalakan/mematikan Dynamic Island langsung dari panel Quick Settings |
| **Boot &amp; Update Recovery** | [`BootReceiver`](app/src/main/java/com/dynamicbeta/app/service/BootReceiver.kt) menangani `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`, dan `MY_PACKAGE_REPLACED` |
| **Display Cutout** | Penyesuaian `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` (API 30+) dan `SHORT_EDGES` (API 28&ndash;29) |
| **Torch Strength** | `CameraManager.turnOnTorchWithStrengthLevel` (API 33+) dengan fallback toggle standar |

---

## Permissions and Privacy

**Dynamic Beta v1.2.1** menerapkan arsitektur **Minimal Permission**. Aplikasi **TIDAK menggunakan** `NotificationListenerService`, `POST_NOTIFICATIONS`, `READ_PHONE_STATE`, `ANSWER_PHONE_CALLS`, `READ_CALL_LOG`, maupun `BIND_ACCESSIBILITY_SERVICE`.

| Izin Manifest | Kategori | Kegunaan |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | Wajib | Menampilkan overlay kapsul Dynamic Island melalui `WindowManager` |
| `FOREGROUND_SERVICE` &amp; `FOREGROUND_SERVICE_SPECIAL_USE` | Otomatis | Menjaga layanan overlay tetap berjalan di latar belakang pada Android 14+ |
| `BLUETOOTH_CONNECT` (`BLUETOOTH` &amp; `BLUETOOTH_ADMIN` maxSdk 30) | Opsional | Membaca nama dan status baterai perangkat audio Bluetooth |
| `ACCESS_NOTIFICATION_POLICY` | Opsional | Mengubah status *Do Not Disturb* melalui kontrol cepat |
| `WRITE_SETTINGS` | Opsional | Menyesuaikan kecerahan layar dari kontrol cepat kapsul |
| `ACTIVITY_RECOGNITION` | Opsional | Membaca sensor penghitung langkah harian (`TYPE_STEP_COUNTER`) |
| `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | Sistem &amp; Updater | Mendeteksi status Wi-Fi/jaringan lokal serta memeriksa &amp; mengunduh pembaruan dari GitHub Releases |
| `REQUEST_INSTALL_PACKAGES` | Opsional (Updater) | Meluncurkan Android Package Installer setelah pembaruan APK terverifikasi |
| `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `WAKE_LOCK`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Otomatis / Opsional | Auto-start pasca reboot, umpan balik haptik, dan pengecualian optimasi baterai OEM |

---

## Android Compatibility

| Spesifikasi | Dukungan |
|---|---|
| **Minimum SDK** | `API 26` (Android 8.0 Oreo) |
| **Target &amp; Compile SDK** | `API 35` (Android 15) |
| **Dukungan Layar** | Punch-hole, waterdrop notch, portrait, &amp; landscape |
| **Arsitektur CPU** | Universal APK (Kotlin/Compose tanpa native C++/Rust ABI tambahan) |

> [!TIP]
> Pada ROM OEM dengan manajemen latar belakang ketat (**Infinix XOS**, **Xiaomi HyperOS/MIUI**, **OPPO ColorOS**, **Vivo Funtouch OS**), aktifkan **Auto-start**, atur baterai ke **Unrestricted / Tanpa Pembatasan**, dan kunci aplikasi di **Recent Apps**.

---

## Installation Guide

### Melalui APK Resmi (Direkomendasikan)
1. Buka halaman **[Latest Release (v1.2.1)](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)**.
2. Unduh aset **`Dynamic-Beta-v1.2.1.apk`** (`1,78 MB` / `1.869.585` byte).
3. Ketuk file APK pada perangkat Android Anda, izinkan **Instal aplikasi dari sumber tidak dikenal** bila diminta, lalu tekan **Install**.
4. Buka **Dynamic Beta**, masuk ke tab **Pengaturan**, berikan izin **Display Over Other Apps**, lalu aktifkan layanan melalui tab **Home** atau **Quick Settings Tile**.

### Melalui ADB
```bash
adb install -r Dynamic-Beta-v1.2.1.apk
```

---

## Build Instructions

### Prasyarat
- **JDK 17** (Eclipse Temurin / OpenJDK 17)
- **Android SDK 35** (`compileSdk = 35`, `minSdk = 26`)
- **Gradle 8.9** (sudah tersedia lewat Gradle Wrapper `./gradlew`)

### Langkah Build dari Source Code
1. Clone repository:
   ```bash
   git clone https://github.com/Vin14-dev/Dynamic-Beta.git
   cd Dynamic-Beta
   ```
2. Buka folder di Android Studio (otomatis membuat `local.properties`) atau buat `local.properties` dengan `sdk.dir=/path/to/Android/Sdk`.
3. Jalankan unit test (`30` tests):
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build APK Debug:
   ```bash
   ./gradlew assembleDebug
   ```
5. Build APK Release (opsional dengan konfigurasi signing keystore milik Anda melalui properti Gradle `DYNAMICBETA_STORE_FILE`, `DYNAMICBETA_STORE_PASSWORD`, `DYNAMICBETA_KEY_ALIAS`, `DYNAMICBETA_KEY_PASSWORD`):
   ```bash
   ./gradlew assembleRelease
   ```

---

## Project Architecture

```text
Dynamic-Beta/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/
│       ├── android-ci.yml
│       └── release.yml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/dynamicbeta/app/
│       │   │   ├── core/          # Animation, Overlay, Permissions, System Controls, Theme, Utils
│       │   │   ├── data/          # SettingsDataStore & SettingsRepository
│       │   │   ├── domain/        # IslandEntities & Domain Models
│       │   │   ├── features/      # Alarm, Battery, Bluetooth, Flashlight, Lockscreen, Music, NFC, SystemEvents, Timer, Update, Wi-Fi
│       │   │   ├── island/        # IslandEngine, PriorityManager, ActivityQueue, SecondaryBubbleManager, Layouts, IconResolver
│       │   │   ├── presentation/  # Home, Features, Appearance, Settings, About, Update, Splash
│       │   │   └── service/       # IslandOverlayService, IslandTileService, BootReceiver
│       │   └── res/
│       └── test/                  # 30 Unit Tests (IslandEngine, MusicSystem, PersistentThreePillAndAnimation, TimeFormatter, UpdateChecker)
├── assets/                        # Logo SVG/PNG, Animated SVG/GIF, Banner, & Social Preview
├── screenshots/                   # Tangkapan layar aplikasi asli
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── CHANGELOG.md
├── CONTRIBUTING.md
├── CODE_OF_CONDUCT.md
├── SECURITY.md
└── LICENSE
```

---

## Technology Stack

| Lapisan | Teknologi |
|---|---|
| **Bahasa** | Kotlin `2.0.21` |
| **Build System** | Android Gradle Plugin `8.7.3` &middot; Gradle `8.9` &middot; JDK `17` |
| **UI Toolkit** | Jetpack Compose BOM `2024.12.01` &middot; Material 3 &middot; Material Icons Extended |
| **Navigasi & Lifecycle** | Navigation Compose `2.8.5` &middot; Lifecycle `2.8.7` &middot; Activity Compose `1.9.3` |
| **Asinkron & State** | Kotlinx Coroutines `1.9.0` &middot; `StateFlow` |
| **Persistensi & Background** | DataStore Preferences `1.1.1` &middot; WorkManager `2.9.1` |
| **Media** | Media3 Session `1.5.1` &middot; `AudioManager.AudioPlaybackCallback` |
| **Optimasi Release** | R8 Full Minification (`isMinifyEnabled = true`) &amp; Resource Shrinking (`isShrinkResources = true`) |
| **Pengujian** | JUnit `4.13.2` &middot; `kotlinx-coroutines-test` `1.9.0` &middot; `org.json` |

---

## Changelog

Ringkasan perubahan **v1.2.1**:
- Peluncuran **Open Source (MIT)** dengan source code lengkap.
- Penambahan sistem **Three-Pill Multitasking**, **Music Island** dengan **Live Equalizer**, **Artwork Glow**, **Vinyl Artwork**, dan **GitHub In-App Update Checker** dengan `ApkVerifier`.
- Penghapusan seluruh ketergantungan pada `NotificationListenerService`, `POST_NOTIFICATIONS`, izin telepon, dan `AccessibilityService`.

Lihat riwayat lengkap pada **[CHANGELOG.md](CHANGELOG.md)**.

---

## Contributing Guide

Kontribusi dari komunitas sangat terbuka! Sebelum mengajukan Pull Request:
- Baca panduan lengkap di **[CONTRIBUTING.md](CONTRIBUTING.md)**.
- Patuhi kode etik komunitas di **[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)**.
- Laporkan celah keamanan secara bertanggung jawab melalui **[SECURITY.md](SECURITY.md)**.

---

## License

**Dynamic Beta** dirilis sebagai perangkat lunak sumber terbuka di bawah **[MIT License](LICENSE)**.

---

## Developer Credits

<div align="center">

Dikembangkan dan dipelihara oleh **Vinzx14** ([`@Vin14-dev`](https://github.com/Vin14-dev))

</div>
