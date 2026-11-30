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

<p><strong>Modern Android Dynamic Island with Three-Pill Multitasking &amp; Minimal Permission Privacy</strong></p>

<p>
  <a href="README.md"><img src="https://img.shields.io/badge/Bahasa_Indonesia-Utama-17191C?style=for-the-badge" alt="Bahasa Indonesia" /></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/English-Documentation-168BFF?style=for-the-badge" alt="English Documentation" /></a>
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
  <a href="README.md"><strong>Indonesian Docs</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="CHANGELOG.md"><strong>Changelog</strong></a>
</p>

</div>

---

## Project Introduction

**Dynamic Beta** is a native Android Dynamic Island application built entirely with **Kotlin** and **Jetpack Compose (Material 3)**. It delivers a responsive, interactive capsule around the front camera cutout (*punch-hole* / *notch*) featuring a mathematically centered **Three-Pill Multitasking** architecture, fluid physics animations, and a strict minimal-permission privacy model without `NotificationListenerService`, call permissions, or `AccessibilityService`.

## About Dynamic Beta

Unlike conventional overlay apps that demand full notification reading or accessibility access, **Dynamic Beta v1.2.1** relies exclusively on official Android system APIs to detect active media playback, system alarms, battery telemetry, network state, Bluetooth audio devices, and hardware sensors efficiently.

| Project Attribute | Verified Details |
|---|---|
| **Application Name** | Dynamic Beta |
| **Package Name** | `com.dynamicbeta.app` |
| **Current Version** | `v1.2.1` (`versionCode: 3`) |
| **Platform &amp; SDK** | Android 8.0 Oreo (`API 26`) &ndash; Android 15 (`API 35`) |
| **Language &amp; UI** | 100% Native Kotlin + Jetpack Compose (Material 3) |
| **Architecture** | MVVM + Clean Architecture + StateFlow + Coroutines + DataStore |
| **License** | [MIT License](LICENSE) |

---

## Main Features

- **Three-Pill Multitasking System**: Displays up to 3 concurrent activities (`Left Pill`, `Main Center Island`, `Right Pill`) backed by `ActivityQueue` overflow promotion.
- **Music Island**: Active media detection, native playback controls (`Play`/`Pause`/`Next`/`Previous`), **Live Equalizer** (`30 FPS` / `60 FPS` / `Display`), **Artwork Glow**, **Vinyl Artwork**, and **Horizontal Swipe** gestures.
- **System Clock Timer, Stopwatch &amp; Alarm**: Integrates directly with the device's built-in Clock app via `AlarmManager` and `AlarmClock`.
- **Native System Activity Islands**: Battery & Charging telemetry, Bluetooth audio & device battery, Wi-Fi, Hotspot, VPN, Flashlight (including Android 13+ torch strength levels), Adaptive Brightness, Ring Mode, DND, Airplane Mode, NFC, USB, and Step Counter.
- **Always-On Idle &amp; Lockscreen**: Pure `#000000` idle capsule with *Hide Idle Automatically* options and cutout-safe lock/unlock animation.
- **Full Customization &amp; Live Preview**: Independent sizing per Bubble category, per-island text visibility, *Landscape* &amp; *Gaming Mode* rules, and a real-time *Animation Engine* preview.
- **GitHub In-App Update Checker**: Fetches stable releases from GitHub Releases and verifies package name plus signing certificate integrity via `ApkVerifier`.

---

## Detailed Feature Descriptions

<details>
<summary><strong>1. Music Island, Live Equalizer &amp; Smart Media Filter</strong></summary>

- **Audio Session Detection**: Uses `AudioManager.AudioPlaybackCallback` and `MediaSessionManager` to track genuine active audio playback without falsely triggering when a music app is merely opened.
- **Smart App Filtering (`MusicAppFilter`)**: Filters out short-form video apps such as TikTok, YouTube, and YouTube Shorts so Music Island stays focused on music and audio players.
- **Visual &amp; Gesture Controls**: Includes **Live Equalizer** with selectable frame rates (`30 FPS`, `60 FPS`, or `Display`), **Artwork Glow**, rotating **Vinyl Artwork**, and **Horizontal Swipe** actions (`Switch Track` or `Switch Card`).

</details>

<details>
<summary><strong>2. System Clock Timer, Stopwatch &amp; Alarm</strong></summary>

- Reads upcoming system alarms in real time via `AlarmManager.nextAlarmClock` (`ACTION_NEXT_ALARM_CLOCK_CHANGED`).
- Dispatches `AlarmClock.ACTION_SET_TIMER` directly to the built-in Clock app without maintaining duplicate internal alarm schedulers.

</details>

<details>
<summary><strong>3. Power, Network &amp; Hardware Telemetry</strong></summary>

- **Battery Island**: Reports battery percentage, charging source (`AC`, `USB`, `Wireless`), current (mA), and power (W).
- **Bluetooth &amp; Connectivity**: Shows connected Bluetooth audio device name and battery level alongside Wi-Fi, Hotspot, and VPN states.
- **Hardware Events**: Flashlight control (`CameraManager` with API 33+ strength levels), Adaptive Brightness, Ring Mode, Do Not Disturb, Airplane Mode, NFC, USB, and daily step counter (`TYPE_STEP_COUNTER`).

</details>

<details>
<summary><strong>4. GitHub In-App Updater &amp; ApkVerifier</strong></summary>

- Queries `https://api.github.com/repos/Vin14-dev/Dynamic-Beta/releases/latest` via `GitHubReleaseService` (scheduled via `WorkManager` or triggered manually).
- Downloads updates with `UpdateDownloadManager` and validates both `com.dynamicbeta.app` package identity and SHA-256 signing certificate match in `ApkVerifier` before invoking the Android Package Installer through `FileProvider`.

</details>

---

## Screenshots Gallery

Real screenshots captured directly on a physical Android device running **Dynamic Beta v1.2.1**:

<div align="center">
<table>
  <tr>
    <td align="center" width="25%">
      <img src="screenshots/home.jpg" alt="Dynamic Beta Home Screen" width="100%" /><br/>
      <sub><strong>Home</strong><br/>Service status, live preview, &amp; 3-Pill interactive demos</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/features.jpg" alt="Dynamic Beta Features Screen" width="100%" /><br/>
      <sub><strong>Features</strong><br/>Music Island, Live Equalizer, Glow, Vinyl &amp; gestures</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/appearance.jpg" alt="Dynamic Beta Appearance Screen" width="100%" /><br/>
      <sub><strong>Appearance</strong><br/>Live Portrait/Landscape preview, Bubble, 3-Pill &amp; sizing</sub>
    </td>
    <td align="center" width="25%">
      <img src="screenshots/settings.jpg" alt="Dynamic Beta Settings Screen" width="100%" /><br/>
      <sub><strong>Settings</strong><br/>Minimal permissions (2/2 core), Always-On &amp; Lockscreen</sub>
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

The island state pipeline is coordinated by [`IslandEngine`](app/src/main/java/com/dynamicbeta/app/island/IslandEngine.kt), [`ActivityPriorityManager`](app/src/main/java/com/dynamicbeta/app/island/ActivityPriorityManager.kt), and [`IslandActivityManager`](app/src/main/java/com/dynamicbeta/app/island/IslandActivityManager.kt) over reactive `StateFlow`:

1. **Event Capture**: Feature controllers (`Battery`, `Bluetooth`, `Music`, `Network`, `Alarm`, `Timer`, `Flashlight`, `NFC`, `Lockscreen`) publish activities into `IslandEngine`.
2. **Priority &amp; Deduplication**: `IslandActivityManager` prevents duplicate entries by activity type and preserves initial timestamps across live updates.
3. **Layout Projection**: [`PortraitLayout`](app/src/main/java/com/dynamicbeta/app/island/PortraitLayout.kt) and [`LandscapeLayout`](app/src/main/java/com/dynamicbeta/app/island/LandscapeLayout.kt) render `COMPACT`, `EXPANDED`, or `BRIEF_IDLE` states accurately around the camera cutout.

---

## Multi-Pill System

The **Three-Pill** layout partitions the upper status region symmetrically into three active slots:

```text
[ LEFT PILL ]    [ MAIN CENTER ISLAND ]    [ RIGHT PILL ]
   Rank #3          Primary Activity          Rank #2
```

- **Center-Anchored Geometry**: The Main Center Island stays mathematically locked to horizontal screen center so side pills never shift the camera cutout anchor.
- **Overflow Promotion (`ActivityQueue`)**: When more than 3 activities are active concurrently (such as Music + Hotspot + Bluetooth + Charging), the 4th+ activities queue cleanly in `ActivityQueue` and promote automatically as slots free up.
- **Interactive Slot Swap**: Tapping the left or right pill brings that activity to center focus for immediate interaction.

---

## Music Island

- **Smart Playback Lifecycle**: Activates strictly on live playback states (`PLAYING` / `PAUSED`), preventing false triggers when a player is merely opened.
- **Artwork Priority Pipeline (`MusicArtworkLoader`)**: Resolves artwork sequentially via `ART` &rarr; `ALBUM_ART` &rarr; `DISPLAY_ICON` &rarr; `URI` &rarr; fallback app icon.
- **Customization**: Supports independent Bubble sizing, **Live Equalizer** (`30 FPS`, `60 FPS`, `Display`), **Artwork Glow**, **Vinyl Artwork**, and **Horizontal Swipe** behavior (`Switch Track` or `Switch Card`).

---

## Always-On System

- **Pure Black Capsule (`#000000`)**: Renders as a minimal pure-black pill blending cleanly with the front camera cutout when idle.
- **Independent Sizing**: Always-On Idle dimensions are stored independently from activity Bubble categories (`Music`, `Timer`, `Alarm`, `Compact`, etc.).
- **Hide Idle Automatically**: Configurable idle auto-hide timer or persistent always-visible mode.
- **Lockscreen Mode**: Displays a lock indicator on the lockscreen and plays an unlock animation upon device unlock, even while Music Island is active.

---

## Customization

All settings persist locally via `DataStore Preferences` and reflect immediately in the **Live Dynamic Island Preview**:

- **Always-On**: X/Y offsets, width, height, corner radius, and border mode.
- **Bubble**: Independent dimensions per activity category (`Music`, `Timer`, `Alarm`, `Compact`, etc.).
- **3-Pill**: Toggle and side-pill multitasking behavior.
- **Text Visibility**: Independent text visibility rules per Island target (`Default`, `Hide All Text`, `Custom`).
- **Landscape &amp; Gaming Mode**: Repositions the capsule to top-left or top-right in landscape orientation and suppresses auto-expansion during gameplay.

---

## Animation System

All motion is orchestrated by [`UniversalAnimationController`](app/src/main/java/com/dynamicbeta/app/core/animation/UniversalAnimationController.kt) and [`IslandAnimationSpecs`](app/src/main/java/com/dynamicbeta/app/core/animation/IslandAnimationSpecs.kt):

- **Calibrated Easing Curves**: `FluidOutEasing` (`CubicBezierEasing(0.20f, 0.88f, 0.24f, 1.0f)`) for natural expansion and `SmoothCollapseEasing` (`CubicBezierEasing(0.32f, 0.0f, 0.20f, 1.0f)`) for smooth contraction.
- **Tunable Physics**: Configurable *Expand Style*, *Elasticity*, animation speed multiplier, and motion intensity.
- **Opening Animation**: [`OpeningAnimationOverlay`](app/src/main/java/com/dynamicbeta/app/presentation/splash/OpeningAnimation.kt) morphs a central dot into the Dynamic Beta identity mark.
- **Reduced Motion &amp; Battery Saver**: Automatically switches to reduced motion when *Reduce Effects* is enabled, system animator scale is `<= 0.05f`, or Battery Saver is active.

---

## Android System Integrations

| Integration Component | Official Android Implementation |
|---|---|
| **Overlay Rendering** | `WindowManager` (`TYPE_APPLICATION_OVERLAY`) in [`IslandOverlayService`](app/src/main/java/com/dynamicbeta/app/service/IslandOverlayService.kt) with `foregroundServiceType="specialUse"` |
| **Quick Settings Tile** | [`IslandTileService`](app/src/main/java/com/dynamicbeta/app/service/IslandTileService.kt) to toggle Dynamic Island directly from Quick Settings |
| **Boot &amp; Update Recovery** | [`BootReceiver`](app/src/main/java/com/dynamicbeta/app/service/BootReceiver.kt) handling `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`, and `MY_PACKAGE_REPLACED` |
| **Display Cutout** | Supports `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` (API 30+) and `SHORT_EDGES` (API 28&ndash;29) |
| **Torch Strength** | `CameraManager.turnOnTorchWithStrengthLevel` (API 33+) with standard on/off fallback |

---

## Permissions and Privacy

**Dynamic Beta v1.2.1** enforces a **Minimal Permission** architecture. It **does NOT use** `NotificationListenerService`, `POST_NOTIFICATIONS`, `READ_PHONE_STATE`, `ANSWER_PHONE_CALLS`, `READ_CALL_LOG`, or `BIND_ACCESSIBILITY_SERVICE`.

| Manifest Permission | Requirement | Purpose |
|---|---|---|
| `SYSTEM_ALERT_WINDOW` | Required | Renders the Dynamic Island overlay via `WindowManager` |
| `FOREGROUND_SERVICE` &amp; `FOREGROUND_SERVICE_SPECIAL_USE` | Automatic | Keeps the overlay service running reliably on Android 14+ |
| `BLUETOOTH_CONNECT` (`BLUETOOTH` &amp; `BLUETOOTH_ADMIN` maxSdk 30) | Optional | Reads connected Bluetooth audio device name and battery level |
| `ACCESS_NOTIFICATION_POLICY` | Optional | Toggles *Do Not Disturb* from expanded quick controls |
| `WRITE_SETTINGS` | Optional | Adjusts screen brightness from expanded quick controls |
| `ACTIVITY_RECOGNITION` | Optional | Reads daily step counter sensor (`TYPE_STEP_COUNTER`) |
| `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | System &amp; Updater | Monitors local Wi-Fi/network state and checks/downloads GitHub Releases updates |
| `REQUEST_INSTALL_PACKAGES` | Optional (Updater) | Launches Android Package Installer after verified APK download |
| `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `WAKE_LOCK`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Automatic / Optional | Auto-start after reboot, subtle haptic feedback, and OEM battery optimization exemption |

---

## Android Compatibility

| Specification | Support |
|---|---|
| **Minimum SDK** | `API 26` (Android 8.0 Oreo) |
| **Target &amp; Compile SDK** | `API 35` (Android 15) |
| **Display Support** | Punch-hole, waterdrop notch, portrait, &amp; landscape |
| **CPU Architecture** | Universal APK (pure Kotlin/Compose with no extra native C++/Rust ABIs) |

> [!TIP]
> On OEM ROMs with aggressive background restrictions (**Infinix XOS**, **Xiaomi HyperOS/MIUI**, **OPPO ColorOS**, **Vivo Funtouch OS**), enable **Auto-start**, set battery mode to **Unrestricted**, and lock Dynamic Beta in **Recent Apps**.

---

## Installation Guide

### Via Official APK (Recommended)
1. Open **[Latest Release (v1.2.1)](https://github.com/Vin14-dev/Dynamic-Beta/releases/latest)**.
2. Download **`Dynamic-Beta-v1.2.1.apk`** (`1.78 MB` / `1,869,585` bytes).
3. Open the APK on your Android device, allow **Install unknown apps** if prompted, and tap **Install**.
4. Open **Dynamic Beta**, navigate to **Settings**, grant **Display Over Other Apps**, and enable the service from the **Home** tab or **Quick Settings Tile**.

### Via ADB
```bash
adb install -r Dynamic-Beta-v1.2.1.apk
```

---

## Build Instructions

### Prerequisites
- **JDK 17** (Eclipse Temurin / OpenJDK 17)
- **Android SDK 35** (`compileSdk = 35`, `minSdk = 26`)
- **Gradle 8.9** (included via Gradle Wrapper `./gradlew`)

### Build from Source
1. Clone the repository:
   ```bash
   git clone https://github.com/Vin14-dev/Dynamic-Beta.git
   cd Dynamic-Beta
   ```
2. Open the project in Android Studio (which generates `local.properties`) or create `local.properties` containing `sdk.dir=/path/to/Android/Sdk`.
3. Run the unit test suite (`30` tests):
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build the Debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
5. Build the Release APK (optionally supply your own keystore via Gradle properties `DYNAMICBETA_STORE_FILE`, `DYNAMICBETA_STORE_PASSWORD`, `DYNAMICBETA_KEY_ALIAS`, `DYNAMICBETA_KEY_PASSWORD`):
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
├── screenshots/                   # Real application screenshots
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

| Layer | Technology |
|---|---|
| **Language** | Kotlin `2.0.21` |
| **Build System** | Android Gradle Plugin `8.7.3` &middot; Gradle `8.9` &middot; JDK `17` |
| **UI Toolkit** | Jetpack Compose BOM `2024.12.01` &middot; Material 3 &middot; Material Icons Extended |
| **Navigation &amp; Lifecycle** | Navigation Compose `2.8.5` &middot; Lifecycle `2.8.7` &middot; Activity Compose `1.9.3` |
| **Async &amp; State** | Kotlinx Coroutines `1.9.0` &middot; `StateFlow` |
| **Persistence &amp; Background** | DataStore Preferences `1.1.1` &middot; WorkManager `2.9.1` |
| **Media** | Media3 Session `1.5.1` &middot; `AudioManager.AudioPlaybackCallback` |
| **Release Optimization** | R8 Full Minification (`isMinifyEnabled = true`) &amp; Resource Shrinking (`isShrinkResources = true`) |
| **Testing** | JUnit `4.13.2` &middot; `kotlinx-coroutines-test` `1.9.0` &middot; `org.json` |

---

## Changelog

Highlights for **v1.2.1**:
- Official **Open Source (MIT)** launch with full Kotlin &amp; Jetpack Compose source code.
- **Three-Pill Multitasking**, **Music Island** with **Live Equalizer**, **Artwork Glow**, **Vinyl Artwork**, and **GitHub In-App Update Checker** with `ApkVerifier`.
- Removed dependencies on `NotificationListenerService`, `POST_NOTIFICATIONS`, phone call permissions, and `AccessibilityService`.

See full details in **[CHANGELOG.md](CHANGELOG.md)**.

---

## Contributing Guide

Contributions are welcome! Before opening a Pull Request:
- Read **[CONTRIBUTING.md](CONTRIBUTING.md)**.
- Follow **[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)**.
- Report security issues responsibly via **[SECURITY.md](SECURITY.md)**.

---

## License

**Dynamic Beta** is open-source software licensed under the **[MIT License](LICENSE)**.

---

## Developer Credits

<div align="center">

Developed and maintained by **Vinzx14** ([`@Vin14-dev`](https://github.com/Vin14-dev))

</div>
