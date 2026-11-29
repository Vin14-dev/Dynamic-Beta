<div align="center">

<img src="assets/header-logo.svg" alt="Dynamic Beta — Modern Android Dynamic Island Application" width="100%" />

<br/>

<p align="center">
  <a href="README.md"><img src="https://img.shields.io/badge/🇮🇩_Bahasa_Indonesia-Utama-1E293B?style=for-the-badge" alt="Bahasa Indonesia" /></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/🇬🇧_English-Documentation-3B82F6?style=for-the-badge" alt="English Documentation" /></a>
</p>

<p align="center">
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><img src="https://img.shields.io/github/v/release/Vin14-dev/Dynamic-Beta?style=for-the-badge&color=3B82F6&labelColor=0d1117&label=Release" alt="Latest Release" /></a>
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases"><img src="https://img.shields.io/github/downloads/Vin14-dev/Dynamic-Beta/total?style=for-the-badge&color=38BDF8&labelColor=0d1117&label=Downloads" alt="Total Downloads" /></a>
  <img src="https://img.shields.io/badge/APK_Size-~1.55_MB-10B981?style=for-the-badge&labelColor=0d1117" alt="APK Size ~1.55 MB" />
  <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26%2B)-3DDC84?style=for-the-badge&labelColor=0d1117&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Status-Closed_Source-F59E0B?style=for-the-badge&labelColor=0d1117" alt="Closed Source" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Proprietary-8B5CF6?style=for-the-badge&labelColor=0d1117" alt="Proprietary License" /></a>
</p>

<h1>Dynamic Beta</h1>

<p><strong>Modern Android Dynamic Island Application</strong> — A native Android Dynamic Island application built with Kotlin &amp; Jetpack Compose, featuring a minimal, responsive, and battery-efficient capsule design.</p>

<p align="center">
  <a href="https://github.com/Vin14-dev/Dynamic-Beta/releases/latest"><strong>⬇️ Download Latest APK</strong></a>
  &nbsp;·&nbsp;
  <a href="CHANGELOG.md"><strong>📋 Changelog</strong></a>
  &nbsp;·&nbsp;
  <a href="README.md"><strong>🇮🇩 Baca dalam Bahasa Indonesia</strong></a>
</p>

</div>

> [!NOTE]
> **Dynamic Beta** is **Closed Source** (proprietary software). This public repository serves as the official application landing page, documentation hub, release tracker, and official APK distribution channel. Application source code is not published.

---

<h2 align="center">⬇️ Download Latest APK</h2>

<div align="center">

Download the official **Dynamic Beta** release directly from GitHub Releases:

[![Download Latest APK](https://img.shields.io/badge/Download_Latest_APK-v1.0.0_(~1.55_MB)-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)

| Release Attribute | Details |
|---|---|
| **File Name** | `DynamicBeta-release.apk` |
| **Version** | `v1.0.0` (`versionCode: 1`) |
| **Package Name** | `com.dynamicbeta.app` |
| **APK Size** | `1.55 MB` (`1,629,042` bytes) |
| **Minimum Android** | Android 8.0 Oreo (`API 26`) |
| **Target SDK** | Android 15 (`API 35`) |
| **Signature Verification** | APK Signature Scheme v2 (Verified) |

</div>

---

<h2 align="center">🔍 Application Preview</h2>

Dynamic Beta places an interactive capsule around the front camera cutout (*punch-hole* / *notch*) that dynamically adapts to device activity:

| Capsule Mode | Compact View | Expanded / Interactive View |
|---|---|---|
| **Always-On Idle** | Pure black `#000000` capsule with zero visual clutter | Quick Controls for screen brightness and Do Not Disturb |
| **Music Island** | Mini album artwork + playback indicator | Full 5-element layout: album cover, Play/Pause, elapsed time, total duration, & live progress bar |
| **Split Notification** | App icon bubble beside Music Island | Tap the bubble to inspect the notification without replacing music controls |
| **Phone Call Island** | Green phone icon & live call duration | Incoming Call view with contact photo/initials and **Accept / Decline** actions |
| **Timer & Alarm** | Active countdown or alarm from system Clock app | Remaining time synced directly via `NotificationListenerService` |
| **Battery & Bluetooth** | Battery percentage, charging state, & audio icon | Power source details (USB/AC/Wireless) and connected Bluetooth device name |

---

<h2 align="center">📱 Screenshots</h2>

<div align="center">

> [!IMPORTANT]
> Real-device screenshots are not yet available for this initial release and will be added to the [`screenshots/`](screenshots/) directory once captured directly from a physical device. No simulated or fabricated screenshots are shown.

</div>

---

<h2 align="center">💡 About Dynamic Beta</h2>

**Dynamic Beta** is built to deliver a clean, lightweight **Dynamic Island** experience on Android without requiring root access or `AccessibilityService`, avoiding conflicts with banking and security-sensitive apps.

All processing runs **100% locally on-device** with no `INTERNET` permission, no third-party analytics, and an ultra-compact release binary (`~1.55 MB`) achieved through **R8 full minification** and **resource shrinking**.

---

<h2 align="center">✨ Features</h2>

<table>
  <tr>
    <td width="50%" valign="top">

### 🎯 Core & Visuals
- **Always-On Idle Mode** with pure `#000000` capsule
- **Lockscreen Mode** with closed lock indicator & unlock animation
- **3 Notification Island Styles**: `Card`, `Pill`, and `Icon`
- **Multi-Activity Queue** supporting up to 3 simultaneous pills
- **Granular Customization** for bubble shapes & per-island text visibility

    </td>
    <td width="50%" valign="top">

### ⚡ Activity & System
- **Music Island (5 Elements)** powered by `MediaSessionManager`
- **Split Notification Bubble** without interrupting music controls
- **Phone Call Island** (Incoming & Active Call)
- **Timer & Alarm** synced directly from the system Clock app
- **Battery & Bluetooth Island** (Charging, Full, Low, & Bluetooth Audio)
- **Landscape & Gaming Mode** to stay compact while gaming

    </td>
  </tr>
</table>

---

<h2 align="center">🧩 Detailed Features</h2>

<details>
<summary><strong>1. Music Island &amp; Split Notification Bubble</strong></summary>

- Reads active media playback sessions via `MediaSessionManager`.
- Displays 5 core elements: **Album Cover**, **Play/Pause Button**, **Elapsed Time**, **Total Duration**, and a real-time **Progress Bar**.
- When an incoming notification (such as a chat message) arrives during music playback, **Split Notification Bubble** places an app icon bubble next to Music Island. Tap to inspect details and dismiss to return seamlessly to music controls.

</details>

<details>
<summary><strong>2. Notification Island &amp; Lockscreen Privacy</strong></summary>

- Supports three display styles: `Card`, `Pill`, and `Icon`.
- Flexible display durations: `Short`, `Normal`, `Long`, `Persistent`, and `Custom`.
- Per-app allowlist filtering, multi-notification queuing, safe duplicate notification handling, and automatic sensitive content masking on the lockscreen.

</details>

<details>
<summary><strong>3. System Clock Timer &amp; Alarm Integration</strong></summary>

- Detects active Timers and Alarms directly from the device's built-in Clock app via `NotificationListenerService`.
- Does not create duplicate internal alarms or require `SCHEDULE_EXACT_ALARM`.

</details>

<details>
<summary><strong>4. Phone Call Island</strong></summary>

- **Incoming Call**: Displays contact photo or initials along with **Accept** and **Decline** buttons.
- **Active Call**: Displays a compact capsule with a green phone icon, live call duration, and active call indicator.

</details>

<details>
<summary><strong>5. Battery, Bluetooth, Landscape &amp; Gaming Mode</strong></summary>

- **Battery & Bluetooth**: Detects charging states (USB, AC, Wireless), fully charged, low battery, battery percentage, and connected Bluetooth audio devices.
- **Landscape Mode**: Automatically repositions the capsule to the top-left or top-right corner when rotated horizontally.
- **Gaming Mode**: Keeps the capsule compact without auto-expanding so touch areas remain unobstructed during gameplay.

</details>

---

<h2 align="center">🤖 Android Compatibility</h2>

| Specification | Support |
|---|---|
| **Minimum SDK** | Android 8.0 Oreo (`API 26`) |
| **Target SDK** | Android 15 (`API 35`) |
| **OS Compatibility** | Android 8.0 through Android 15 / 16 |
| **Display Cutout** | Supports `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` (API 30+) and `SHORT_EDGES` (API 28–29) |
| **Power Efficiency** | Zero polling while idle, `LruCache` icon caching, and reduced effects on Battery Saver |

> [!TIP]
> On devices with aggressive background battery management (such as **Infinix XOS**, **Xiaomi HyperOS/MIUI**, **OPPO ColorOS**, or **Vivo Funtouch OS**), enable **Auto-start**, set battery usage to **Unrestricted**, and lock the app in **Recent Apps** to keep the overlay running reliably.

---

<h2 align="center">📲 Installation Guide</h2>

1. Visit the **[Latest GitHub Releases](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)** page.
2. Download the **`DynamicBeta-release.apk`** asset.
3. Open the downloaded APK file on your Android device.
4. When prompted, allow **Install unknown apps** for your browser or file manager.
5. Tap **Install** and wait for the installation to complete.

Alternatively, install via **ADB**:

```bash
adb install -r DynamicBeta-release.apk
```

---

<h2 align="center">🧭 How to Use</h2>

1. Open **Dynamic Beta**.
2. In the **Settings** tab, grant the two required core permissions:
   - **Display Over Other Apps** (`SYSTEM_ALERT_WINDOW`) to render the Dynamic Island overlay.
   - **Notification Access** (`BIND_NOTIFICATION_LISTENER_SERVICE`) to read notifications, media sessions, calls, and system timers/alarms.
3. Enable the main **Dynamic Island** service toggle on the **Home** tab.
4. Adjust horizontal/vertical offsets, capsule dimensions, and notification styles in the **Appearance** and **Notifications** tabs to align with your device's camera cutout.

---

<h2 align="center">🔐 Permissions</h2>

Dynamic Beta follows a **Minimal Permission** principle and operates **100% locally without `INTERNET` or `BIND_ACCESSIBILITY_SERVICE`**:

| Permission | Requirement | Purpose |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | Required | Renders the Dynamic Island overlay via `WindowManager` |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Required | Reads notifications, `MediaSession` controls, Clock timers/alarms, and calls |
| `POST_NOTIFICATIONS` | Recommended | Maintains Foreground Service stability on Android 13+ |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE` | Automatic | Keeps the overlay service active in the background |
| `BLUETOOTH_CONNECT` | Optional | Reads connected Bluetooth audio device names on Android 12+ |
| `READ_PHONE_STATE` & `ANSWER_PHONE_CALLS` | Optional | Enhances cellular call detection and call control |
| `ACCESS_NOTIFICATION_POLICY` | Optional | Enables Do Not Disturb toggling from expanded idle controls |
| `WRITE_SETTINGS` | Optional | Enables screen brightness adjustment from expanded idle controls |
| `ACTIVITY_RECOGNITION` | Optional | Supports daily step counter tracking |
| `RECEIVE_BOOT_COMPLETED` & `VIBRATE` | Automatic | Restores service after device reboot & provides subtle haptic feedback |

---

<h2 align="center">📦 Version Information</h2>

| Information | Value |
|---|---|
| **Application Name** | Dynamic Beta |
| **Package Name** | `com.dynamicbeta.app` |
| **Version Name** | `1.0.0` |
| **Version Code** | `1` |
| **Release APK Size** | `1.55 MB` (`1,629,042` bytes) |
| **Min SDK / Target SDK** | `API 26` (Android 8.0) / `API 35` (Android 15) |
| **Release Status** | Closed Source Proprietary APK |

---

<h2 align="center">❓ FAQ</h2>

<details>
<summary><strong>Is Dynamic Beta Open Source?</strong></summary>

No. Dynamic Beta is **Closed Source** proprietary software. This repository provides official documentation, release notes, changelogs, and APK distribution via GitHub Releases.

</details>

<details>
<summary><strong>Does Dynamic Beta collect or send any data over the internet?</strong></summary>

No. Dynamic Beta does not declare the `INTERNET` permission in its APK manifest, ensuring all notification, media, and device state processing stays 100% local on your device.

</details>

<details>
<summary><strong>Why does the Dynamic Island hide on the secure lockscreen on some devices?</strong></summary>

Since Android 8.0, Android's security model places `TYPE_APPLICATION_OVERLAY` windows beneath the secure Keyguard for non-system apps. Dynamic Beta handles this gracefully by showing a lock indicator on safe transitions and playing an unlock animation the moment you unlock your device.

</details>

<details>
<summary><strong>Why does the overlay stop after a few hours in the background?</strong></summary>

Some OEM ROMs (such as XOS, MIUI/HyperOS, ColorOS, or Funtouch OS) aggressively kill background services. Ensure **Auto-start** is enabled and battery optimization for Dynamic Beta is set to **Unrestricted**.

</details>

---

<h2 align="center">👨‍💻 Developer Credits</h2>

<div align="center">

Developed by **Vinzx14** ([`@Vin14-dev`](https://github.com/Vin14-dev))

</div>

---

<h2 align="center">📄 License</h2>

<div align="center">

**Dynamic Beta** is proprietary software (**All Rights Reserved**).  
Use of the application and repository documentation is governed by the terms in [`LICENSE`](LICENSE).

</div>
