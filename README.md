<div align="center">

<img src="assets/header-logo.svg" alt="Dynamic Beta — Modern Android Dynamic Island Application" width="100%" />

<br/>

<p align="center">
  <a href="README.md"><img src="https://img.shields.io/badge/🇮🇩_Bahasa_Indonesia-Utama-3B82F6?style=for-the-badge" alt="Bahasa Indonesia" /></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/🇬🇧_English-Documentation-1E293B?style=for-the-badge" alt="English Documentation" /></a>
</p>

<p align="center">
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><img src="https://img.shields.io/github/v/release/Vin14-dev/Dynamic-Beta?style=for-the-badge&color=3B82F6&labelColor=0d1117&label=Rilis" alt="Rilis Terbaru" /></a>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases"><img src="https://img.shields.io/github/downloads/Vin14-dev/Dynamic-Beta/total?style=for-the-badge&color=38BDF8&labelColor=0d1117&label=Unduhan" alt="Total Unduhan" /></a>
  <img src="https://img.shields.io/badge/APK_Size-~1.55_MB-10B981?style=for-the-badge&labelColor=0d1117" alt="Ukuran APK ~1.55 MB" />
  <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26%2B)-3DDC84?style=for-the-badge&labelColor=0d1117&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Status-Closed_Source-F59E0B?style=for-the-badge&labelColor=0d1117" alt="Closed Source" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lisensi-Proprietary-8B5CF6?style=for-the-badge&labelColor=0d1117" alt="Lisensi Proprietary" /></a>
</p>

<h1>Dynamic Beta</h1>

<p><strong>Modern Android Dynamic Island Application</strong> — Aplikasi Dynamic Island native Android berbasis Kotlin &amp; Jetpack Compose dengan desain kapsul minimalis, responsif, dan hemat daya.</p>

<p align="center">
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><strong>⬇️ Download Latest APK</strong></a>
  &nbsp;·&nbsp;
  <a href="CHANGELOG.md"><strong>📋 Changelog</strong></a>
  &nbsp;·&nbsp;
  <a href="README.en.md"><strong>🇬🇧 Read in English</strong></a>
</p>

</div>

> [!NOTE]
> **Dynamic Beta** bersifat **Closed Source** (proprietary). Repository publik ini berfungsi sebagai halaman resmi aplikasi, pusat dokumentasi, pelacakan rilis, serta distribusi APK resmi. Source code aplikasi tidak dipublikasikan.

---

<h2 align="center">⬇️ Download Latest APK</h2>

<div align="center">

Unduh versi rilis resmi **Dynamic Beta** langsung melalui halaman GitHub Releases:

[![Download Latest APK](https://img.shields.io/badge/Download_Latest_APK-v1.0.0_(~1.55_MB)-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)

| Atribut Rilis | Detail |
|---|---|
| **Nama File** | `DynamicBeta-release.apk` |
| **Versi** | `v1.0.0` (`versionCode: 1`) |
| **Package Name** | `com.dynamicbeta.app` |
| **Ukuran APK** | `1,55 MB` (`1.629.042` byte) |
| **Minimum Android** | Android 8.0 Oreo (`API 26`) |
| **Target SDK** | Android 15 (`API 35`) |
| **Verifikasi Tanda Tangan** | APK Signature Scheme v2 (Verified) |

</div>

---

<h2 align="center">🔍 Preview Aplikasi</h2>

Dynamic Beta menghadirkan kapsul interaktif di area kamera depan (*punch-hole* / *notch*) yang beradaptasi secara dinamis sesuai aktivitas perangkat:

| Mode Kapsul | Tampilan Ringkas | Interaksi Saat Diklik / Diperluas |
|---|---|---|
| **Always-On Idle** | Kapsul hitam pekat `#000000` tanpa elemen pengganggu | Menampilkan kontrol cepat (*Quick Controls*), kecerahan, dan DND |
| **Music Island** | Album cover mini + indikator pemutaran | 5 elemen penuh: album cover, Play/Pause, waktu berjalan, total durasi, & progress bar |
| **Split Notification** | Bulatan ikon aplikasi muncul di samping Music Island | Ketuk bulatan untuk melihat detail notifikasi tanpa menutup kontrol musik |
| **Phone Call Island** | Ikon telepon hijau & durasi panggilan aktif | Incoming Call dengan foto/inisial kontak serta tombol **Terima / Tolak** |
| **Timer & Alarm** | Status hitung mundur atau alarm dari aplikasi Jam bawaan | Detail waktu tersisa langsung dari `NotificationListenerService` |
| **Battery & Bluetooth** | Persentase baterai, status pengisian, & ikon perangkat audio | Detail status daya (USB/AC/Wireless) dan nama perangkat Bluetooth |

---

<h2 align="center">📱 Screenshots</h2>

<div align="center">

> [!IMPORTANT]
> Tangkapan layar asli dari perangkat fisik belum tersedia pada rilis awal ini dan akan ditambahkan ke direktori [`screenshots/`](screenshots/) setelah pengambilan gambar langsung dari perangkat selesai dilakukan. Tidak ada tangkapan layar simulasi atau palsu yang ditampilkan.

</div>

---

<h2 align="center">💡 About Dynamic Beta</h2>

**Dynamic Beta** dirancang untuk menghadirkan pengalaman **Dynamic Island** yang bersih, ringan, dan menyatu dengan sistem Android tanpa memerlukan akses root maupun layanan aksesibilitas (`AccessibilityService`) yang berisiko terhadap aplikasi perbankan.

Aplikasi ini berjalan sepenuhnya secara lokal di perangkat (*100% offline processing*), tanpa izin `INTERNET`, tanpa analitik pihak ketiga, dan dengan ukuran biner rilis yang sangat ringkas (`~1,55 MB`) berkat optimasi **R8 full minification** serta **resource shrinking**.

---

<h2 align="center">✨ Features</h2>

<table>
  <tr>
    <td width="50%" valign="top">

### 🎯 Inti & Tampilan
- **Always-On Idle Mode** dengan kapsul hitam pekat `#000000`
- **Lockscreen Mode** dengan indikator gembok tertutup & animasi gembok terbuka
- **3 Gaya Notification Island**: `Card`, `Pill`, dan `Icon`
- **Multi-Activity Queue** hingga 3 pil aktivitas simultan
- **Kustomisasi Tampilan** per kategori & visibilitas teks per target Island

    </td>
    <td width="50%" valign="top">

### ⚡ Aktivitas & Sistem
- **Music Island (5 Elemen)** terintegrasi dengan `MediaSessionManager`
- **Split Notification Bubble** tanpa memutus kontrol pemutaran musik
- **Phone Call Island** (Incoming & Active Call)
- **Timer & Alarm** langsung dari aplikasi Jam bawaan perangkat
- **Battery & Bluetooth Island** (Charging, Full, Low, & Bluetooth Audio)
- **Landscape & Gaming Mode** agar tidak mengganggu saat bermain game

    </td>
  </tr>
</table>

---

<h2 align="center">🧩 Detailed Features</h2>

<details>
<summary><strong>1. Music Island &amp; Split Notification Bubble</strong></summary>

- Membaca sesi media aktif dari pemutar musik melalui `MediaSessionManager`.
- Menampilkan 5 elemen utama: **Album Cover**, **Tombol Play/Pause**, **Waktu Berjalan**, **Total Durasi**, dan **Progress Bar** real-time.
- Saat notifikasi baru (misalnya pesan masuk) tiba ketika musik sedang diputar, **Split Notification Bubble** menampilkan bulatan ikon aplikasi di samping Music Island. Ketuk bulatan untuk membaca detail notifikasi dan tutup untuk langsung kembali ke pemutar musik.

</details>

<details>
<summary><strong>2. Notification Island &amp; Privasi Lockscreen</strong></summary>

- Mendukung tiga gaya visual: `Card`, `Pill`, dan `Icon`.
- Pengaturan durasi tampilan fleksibel: `Short`, `Normal`, `Long`, `Persistent`, dan `Custom`.
- Filter daftar aplikasi yang diizinkan, antrean multi-notifikasi, manajemen notifikasi duplikat yang aman, serta penyembunyian konten sensitif secara otomatis saat layar terkunci.

</details>

<details>
<summary><strong>3. Timer &amp; Alarm Aplikasi Jam Bawaan</strong></summary>

- Mendeteksi aktivitas Timer dan Alarm secara langsung dari aplikasi Jam bawaan perangkat melalui adapter `NotificationListenerService`.
- Tidak membuat layanan alarm internal terpisah dan tidak memerlukan izin `SCHEDULE_EXACT_ALARM`.

</details>

<details>
<summary><strong>4. Phone Call Island</strong></summary>

- **Incoming Call**: Menampilkan foto atau inisial kontak beserta tombol **Terima** dan **Tolak**.
- **Active Call**: Menampilkan kapsul ringkas dengan ikon telepon hijau, durasi panggilan real-time, dan indikator aktivitas panggilan.

</details>

<details>
<summary><strong>5. Battery, Bluetooth, Landscape &amp; Gaming Mode</strong></summary>

- **Battery & Bluetooth**: Mendeteksi status pengisian daya (USB, AC, Wireless), baterai penuh, baterai lemah, persentase daya, serta perangkat audio Bluetooth yang terhubung.
- **Landscape Mode**: Memindahkan posisi kapsul ke sisi kiri atau kanan atas secara otomatis saat layar diputar horizontal.
- **Gaming Mode**: Menjaga kapsul tetap ringkas tanpa ekspansi otomatis agar tidak menghalangi area sentuh saat bermain game.

</details>

---

<h2 align="center">🤖 Android Compatibility</h2>

| Spesifikasi | Dukungan |
|---|---|
| **Minimum SDK** | Android 8.0 Oreo (`API 26`) |
| **Target SDK** | Android 15 (`API 35`) |
| **Kompatibilitas OS** | Android 8.0 hingga Android 15 / 16 |
| **Display Cutout** | Mendukung `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` (API 30+) dan `SHORT_EDGES` (API 28–29) |
| **Efisiensi Daya** | Zero polling saat idle, `LruCache` ikon aplikasi, dan penyesuaian efek pada Battery Saver |

> [!TIP]
> Untuk perangkat dengan manajemen baterai agresif (seperti **Infinix XOS**, **Xiaomi HyperOS/MIUI**, **OPPO ColorOS**, atau **Vivo Funtouch OS**), aktifkan **Auto-start**, pilih mode baterai **Unrestricted / Tanpa Pembatasan**, dan kunci aplikasi di **Recent Apps** agar overlay tetap berjalan stabil.

---

<h2 align="center">📲 Installation Guide</h2>

1. Buka halaman **[GitHub Releases Terbaru](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)**.
2. Unduh aset file **`DynamicBeta-release.apk`**.
3. Buka file APK yang telah diunduh pada perangkat Android Anda.
4. Jika diminta, izinkan opsi **Instal aplikasi dari sumber tidak dikenal** (*Install unknown apps*) untuk browser atau pengelola file Anda.
5. Ketuk **Install** dan tunggu hingga proses pemasangan selesai.

Alternatif pemasangan melalui **ADB** (komputer):

```bash
adb install -r DynamicBeta-release.apk
```

---

<h2 align="center">🧭 How to Use</h2>

1. Buka aplikasi **Dynamic Beta**.
2. Pada tab **Pengaturan**, berikan dua izin inti yang diperlukan:
   - **Display Over Other Apps** (`SYSTEM_ALERT_WINDOW`) agar kapsul dapat tampil di atas aplikasi lain.
   - **Notification Access** (`BIND_NOTIFICATION_LISTENER_SERVICE`) agar kapsul dapat membaca notifikasi, pemutar musik, panggilan, dan timer/alarm.
3. Aktifkan sakelar utama layanan **Dynamic Island** pada tab **Home**.
4. Sesuaikan posisi horizontal/vertikal, ukuran kapsul, serta gaya notifikasi melalui tab **Tampilan** dan **Notif** sesuai posisi kamera depan perangkat Anda.

---

<h2 align="center">🔐 Permissions</h2>

Dynamic Beta menerapkan prinsip **Minimal Permission** dan beroperasi **100% lokal tanpa izin `INTERNET` maupun `BIND_ACCESSIBILITY_SERVICE`**:

| Izin | Status | Kegunaan |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | Wajib | Menampilkan overlay kapsul Dynamic Island melalui `WindowManager` |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Wajib | Membaca notifikasi, kontrol `MediaSession`, Timer/Alarm jam bawaan, dan panggilan |
| `POST_NOTIFICATIONS` | Direkomendasikan | Menjaga kestabilan Foreground Service pada Android 13+ |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE` | Otomatis | Menjalankan layanan overlay secara persisten di latar belakang |
| `BLUETOOTH_CONNECT` | Opsional | Membaca nama perangkat audio Bluetooth pada Android 12+ |
| `READ_PHONE_STATE` & `ANSWER_PHONE_CALLS` | Opsional | Memperkuat deteksi dan kontrol panggilan telepon |
| `ACCESS_NOTIFICATION_POLICY` | Opsional | Toggle mode Jangan Ganggu (*Do Not Disturb*) pada kontrol cepat |
| `WRITE_SETTINGS` | Opsional | Pengaturan kecerahan layar dari kontrol cepat kapsul |
| `ACTIVITY_RECOGNITION` | Opsional | Dukungan fitur penghitung langkah harian |
| `RECEIVE_BOOT_COMPLETED` & `VIBRATE` | Otomatis | Memulihkan layanan setelah reboot & umpan balik haptik lembut |

---

<h2 align="center">📦 Version Information</h2>

| Informasi | Nilai |
|---|---|
| **Application Name** | Dynamic Beta |
| **Package Name** | `com.dynamicbeta.app` |
| **Version Name** | `1.0.0` |
| **Version Code** | `1` |
| **Release APK Size** | `1,55 MB` (`1.629.042` byte) |
| **Min SDK / Target SDK** | `API 26` (Android 8.0) / `API 35` (Android 15) |
| **Release Status** | Closed Source Proprietary APK |

---

<h2 align="center">❓ FAQ</h2>

<details>
<summary><strong>Apakah Dynamic Beta bersifat Open Source?</strong></summary>

Tidak. Dynamic Beta adalah aplikasi **Closed Source** (proprietary). Repository ini hanya menyediakan halaman informasi resmi, dokumentasi, changelog, dan distribusi APK melalui GitHub Releases.

</details>

<details>
<summary><strong>Apakah Dynamic Beta mengumpulkan atau mengirim data ke internet?</strong></summary>

Tidak. Dynamic Beta tidak mendeklarasikan izin `INTERNET` di dalam manifest APK sehingga seluruh pemrosesan notifikasi, media, dan status perangkat berlangsung 100% lokal di perangkat Anda.

</details>

<details>
<summary><strong>Mengapa Dynamic Island hilang di layar kunci (Lockscreen) pada beberapa ponsel?</strong></summary>

Sejak Android 8.0, sistem keamanan Android menempatkan overlay `TYPE_APPLICATION_OVERLAY` di bawah layar kunci aman (Keyguard) untuk aplikasi non-sistem. Dynamic Beta menangani batasan ini dengan menampilkan indikator gembok pada kondisi aman dan memutar animasi gembok terbuka seketika saat kunci layar dibuka.

</details>

<details>
<summary><strong>Mengapa layanan overlay berhenti sendiri setelah beberapa jam?</strong></summary>

Beberapa sistem OEM (seperti XOS, MIUI/HyperOS, ColorOS, atau Funtouch OS) mematikan proses latar belakang secara agresif. Pastikan **Auto-start** aktif dan penghemat baterai untuk Dynamic Beta diatur ke **Unrestricted**.

</details>

---

<h2 align="center">👨‍💻 Developer Credits</h2>

<div align="center">

Dikembangkan oleh **Vinzx14** ([`@Vin14-dev`](https://github.com/Vin14-dev))

</div>

---

<h2 align="center">📄 License</h2>

<div align="center">

**Dynamic Beta** adalah perangkat lunak proprietary (**All Rights Reserved**).  
Penggunaan aplikasi dan dokumentasi tunduk pada ketentuan di dalam file [`LICENSE`](LICENSE).

</div>
