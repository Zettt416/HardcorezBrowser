<div align="center">
  <img src="assets/logo/hardcorez-browser-app-icon.svg" alt="HardcorezBrowser Orbit Void Logo" width="108" height="108" />
  <h1>HardcorezBrowser</h1>
  <p>Privacy &amp; safety-first Android browser powered by Mozilla GeckoView and built-in uBlock Origin, crafted in the Hardcorez Obsidian &amp; Crimson Press design system.</p>
  <p><strong>English</strong> · <a href="README.id.md">Bahasa Indonesia</a> · <a href="GUIDE.md">User Guide</a></p>
</div>

---

## Overview

**HardcorezBrowser** (`com.hardcorez.browser`) is a native Kotlin + Jetpack Compose mobile browser built around transparent privacy controls, zero telemetry bloat, and ergonomic one-handed navigation. It ships two distinct browsing postures, integrates official **uBlock Origin** via GeckoView's `WebExtensionController`, and lets you customize layout and behavior directly on-device.

## Key Features

### 1. Two Explicit Privacy Postures
- **Mode Seimbang (Balanced):** Standard Enhanced Tracking Protection (ETP), Total Cookie Protection, Safe Browsing, HTTPS-Only enforcement, URL tracking-parameter stripping (`utm_*`, `fbclid`, `gclid`, etc.), and compatibility with normal sites and protected media.
- **Mode Ekstrem (Hardcore Lockdown):** Isolated private browsing sessions, strict ETP + fingerprinting protection, enforced pop-up blocking, automatic `FLAG_SECURE` screenshot/screen-recording block, and zero local history recording.

### 2. Built-in Ad & Tracker Defense
- Official **uBlock Origin** auto-installed and enabled in both Normal and Private browsing modes (`extensionsProcessEnabled`).
- Live Shield panel (**Perisai Privasi**) with per-tab blocked tracker and stripped parameter counters plus quick site controls (`HTTPS-Only`, `Block Pop-ups`, `Desktop Site`, `JavaScript`).

### 3. Core Browser Features & Memory Management
- **Flexible On-Device Settings:** Switch language live (`Indonesia` / `English` without restart), theme (`System`, `Dark`, `Light` synced with web `prefers-color-scheme`), move the address bar (`Bottom` or `Top`), pick default search engine (`DuckDuckGo`, `Startpage`, `Brave Search`, `Google`), set startup mode, toggle Quick Bookmarks, tracking parameter stripping, history saving, and instant vs confirmed Burn.
- **Library (`Pustaka`) & Address Suggestions:** Local bookmarks (synced to Start Page `Akses Cepat`), privacy-aware history (recorded only in Balanced mode and wiped immediately on Burn), and live URL bar suggestions.
- **Quick Menu (`⋮`), Guide, Find in Page & Downloads:** One-tap bookmarking, link copying, Android share sheet, native GeckoView `SessionFinder` with live `current/total` match counter, external download handoff to Android `DownloadManager`, and an in-app **Guide** sheet (`?`).
- **One-Tap Burn (`Bakar`):** Closes all tabs and purges cookies, caches, site data, and browsing history on demand.
- **Per-Tab RAM Management (`TabMemoryPolicy`):** Background tabs are throttled via `setActive(false)` + `PRIORITY_DEFAULT`. Up to 4 recent tabs stay live in RAM while older background tabs auto-hibernate with in-memory `SessionState` preservation (`restoreState` on return) and respond to Android `onTrimMemory` pressure.

## Documentation

- [User Guide (English)](GUIDE.md) — Walkthrough of modes, Privacy Shield, settings, Burn, and tab memory policy.
- [Panduan Pengguna (Bahasa Indonesia)](GUIDE.id.md)

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3)
- **Browser Engine:** Mozilla GeckoView (`161.0.20261118180411`) + `WebExtensionController` (`uBlock Origin`)
- **Build System:** Android Gradle Plugin `9.1.0` (built-in Kotlin), Gradle `9.3.1`, R8 minification & resource shrinking (`arm64-v8a` split)
- **Platform Targets:** `minSdk = 26` (Android 8.0+), `targetSdk = 37`, `compileSdk = 37.0`
- **Dependencies:** Zero third-party UI or storage libraries outside AndroidX Compose, Core KTX, Activity Compose, Lifecycle Runtime, and GeckoView.

## Building & Testing (Windows PowerShell)

### Prerequisites
- JDK 17+
- Android SDK with platform `android-37.0`
- `local.properties` pointing to your local Android SDK (`sdk.dir=...`)

### Run Unit Tests, Release APK Build & Lint

```powershell
.\gradlew.bat testDebugUnitTest assembleRelease lintDebug
```

The generated `arm64-v8a` release APK is written to:
`app\build\outputs\apk\release\app-arm64-v8a-release.apk`

### Optional Release Keystore Signing

Release builds read signing credentials from environment variables (never hardcoded) and fall back to the debug keystore when unset:

```powershell
$env:RELEASE_STORE_FILE = "C:\path\to\keystore.jks"
$env:RELEASE_STORE_PASSWORD = "..."
$env:RELEASE_KEY_ALIAS = "..."
$env:RELEASE_KEY_PASSWORD = "..."
.\gradlew.bat assembleRelease
```

### Install to Connected Device via ADB

```powershell
adb install -r app\build\outputs\apk\release\app-arm64-v8a-release.apk
```

## License

Copyright (c) 2026 Zettt416. **All Rights Reserved.**  
See [LICENSE](LICENSE) for full terms.
