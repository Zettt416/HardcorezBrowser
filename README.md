<div align="center">
  <img src="assets/logo/hardcorez-browser-app-icon.svg" alt="HardcorezBrowser Orbit Void Logo" width="108" height="108" />
  <h1>HardcorezBrowser</h1>
  <p>Privacy &amp; safety-first Android browser powered by Mozilla GeckoView, built-in uBlock Origin, DoH+ECH, and 1-tap Embedded Tor, crafted in the Hardcorez Obsidian &amp; Crimson Press design system.</p>
  <p><strong>English</strong> · <a href="README.id.md">Bahasa Indonesia</a> · <a href="GUIDE.md">User Guide</a> · <a href="CHANGELOG.md">Changelog</a></p>
  <p>
    <img src="https://img.shields.io/badge/Version-v0.7.0-10B981?style=for-the-badge" alt="Version v0.7.0" />
    <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26)-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/GeckoView-161-FF7139?style=for-the-badge&logo=mozilla&logoColor=white" alt="GeckoView" />
    <img src="https://img.shields.io/badge/Tor-0.4.9.18-7D4698?style=for-the-badge&logo=torbrowser&logoColor=white" alt="Tor 0.4.9.18" />
    <img src="https://img.shields.io/badge/License-All_Rights_Reserved-14141B?style=for-the-badge" alt="All Rights Reserved" />
  </p>
</div>

---

## Overview

**HardcorezBrowser** (`com.hardcorez.browser`) is a native Kotlin + Jetpack Compose mobile browser built around transparent privacy controls, zero telemetry bloat, and ergonomic one-handed navigation. It ships two distinct browsing postures, integrates official **uBlock Origin** via GeckoView's `WebExtensionController`, and lets you customize layout and behavior directly on-device.

## Key Features

### 1. Two Explicit Privacy Postures
- **Mode Seimbang (Balanced):** Standard Enhanced Tracking Protection (ETP), Total Cookie Protection, Safe Browsing, HTTPS-Only enforcement, URL tracking-parameter stripping (`utm_*`, `fbclid`, `gclid`, etc.), and compatibility with normal sites and protected media.
- **Mode Ekstrem (Hardcore Lockdown):** Isolated private browsing sessions, strict ETP + fingerprinting protection, enforced pop-up blocking, automatic `FLAG_SECURE` screenshot/screen-recording block, and zero local history recording.

### 2. Encrypted DNS (DoH + ECH), 1-Tap Tor & Ad Defense
- **Encrypted DNS (`DoH + ECH`):** Enabled by default using IP-literal bootstrap-free HTTPS resolvers (`Cloudflare 1.1.1.1`, `Quad9 9.9.9.9`, `AdGuard DNS 94.140.14.14`, or System DNS off) via `TRR_MODE_ONLY` with Encrypted Client Hello enabled.
- **1-Tap Embedded Tor Mode:** Built-in `tor-android` daemon routed through a fail-closed GeckoView WebExtension (`tor-proxy@hardcorez.browser`, private mode allowed, `proxyDNS: true`, blocking kill-switch during bootstrap/errors, **New IP / New Circuit** button, WebRTC & HTTP/3 QUIC disabled while active, and zero download/history leaks).
- Official **uBlock Origin** auto-installed and enabled in both Normal and Private browsing modes (`extensionsProcessEnabled`).
- Live Shield panel (**Perisai Privasi**) with per-tab blocked tracker and stripped parameter counters plus quick site controls (`HTTPS-Only`, `Block Pop-ups`, `Desktop Site`, `JavaScript`).

### 3. Core Browser Features & Memory Management
- **Flexible On-Device Settings:** Switch language live (`Indonesia` / `English` without restart), theme (`System`, `Dark`, `Light` synced with web `prefers-color-scheme`), move the address bar (`Bottom` or `Top`), default **Brave Search** with **Automatic AI Answers (`&summary=1`)** toggle (plus `DuckDuckGo`, `Startpage`, `Google`), **Encrypted DNS (DoH + ECH)** provider selector, set startup mode, toggle Quick Bookmarks, tracking parameter stripping, history saving, and instant vs confirmed Burn.
- **Library (`Pustaka`) & Address Suggestions:** Local bookmarks (synced to Start Page `Akses Cepat`), privacy-aware history (recorded only in Balanced mode when Tor is off, and wiped immediately on Burn), and live URL bar suggestions.
- **Quick Menu (`⋮`), Guide, Find in Page & Downloads:** One-tap bookmarking, link copying, Android share sheet, native GeckoView `SessionFinder` with live `current/total` match counter, external download handoff to Android `DownloadManager` (blocked during Tor Mode to prevent clearnet IP leaks), and an in-app **Guide** sheet (`?`).
- **One-Tap Burn (`Bakar`):** Atomically replaces all tabs with a clean Start Page, purges cookies, caches, site data, and browsing history on demand, and rotates the Tor circuit (`NEWNYM`) if Tor is connected.
- **Per-Tab RAM Management (`TabMemoryPolicy`):** Background tabs are throttled via `setActive(false)` + `PRIORITY_DEFAULT`. Up to 4 recent tabs stay live in RAM while older background tabs auto-hibernate with in-memory `SessionState` preservation (`restoreState` on return) and respond to Android `onTrimMemory` pressure.

## Documentation

- [User Guide (English)](GUIDE.md) — Walkthrough of modes, Privacy Shield, settings, Burn, and tab memory policy.
- [Panduan Pengguna (Bahasa Indonesia)](GUIDE.id.md)

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3)
- **Browser Engine & Network Privacy:** Mozilla GeckoView (`161.0.20261118180411`) + `WebExtensionController` (`uBlock Origin` & built-in `tor_proxy`), `info.guardianproject:tor-android` (`0.4.9.18.1`)
- **Build System:** Android Gradle Plugin `9.1.0` (built-in Kotlin), Gradle `9.3.1`, R8 minification & resource shrinking (`arm64-v8a` split)
- **Platform Targets:** `minSdk = 26` (Android 8.0+), `targetSdk = 37`, `compileSdk = 37.0`
- **Dependencies:** AndroidX Compose, Core KTX, Activity Compose, Lifecycle Runtime, GeckoView, and `tor-android` (zero third-party UI, analytics, or storage libraries).

## Building & Testing (Windows PowerShell)

### Prerequisites
- JDK 17+
- Android SDK with platform `android-37.0`
- `local.properties` pointing to your local Android SDK (`sdk.dir=...`)

### Clone & Build

```powershell
git clone https://github.com/Zettt416/HardcorezBrowser.git
Set-Location HardcorezBrowser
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

## Download / APK / Releases

- **GitHub Releases:** No GitHub Release has been published yet.
- **Minimum OS:** Android 8.0+ (API 26), `arm64-v8a` architecture.
- **Installation note:** When sideloading a locally built APK, enable **Install unknown apps** (*unknown sources*) in Android settings or install via ADB.

## Project Structure

```text
app/src/main/
├── assets/extensions/tor_proxy/  # Built-in fail-closed SOCKS5 WebExtension bridge
├── java/com/hardcorez/browser/
│   ├── MainActivity.kt           # Single-activity Jetpack Compose host
│   ├── browser/                  # BrowserController, BrowserDataStore, BrowserSettings, TabMemoryPolicy
│   ├── engine/                   # GeckoEngine, TorManager, PrivacyMode, UrlSanitizer
│   └── ui/                       # BrowserScreen, Sheets, AppStrings, Theme
└── res/xml/                      # Android 12+ zero-backup & data extraction rules
app/src/test/                     # Unit tests (DataStore, TabMemoryPolicy, TorBootstrapParser, UrlSanitizer, AppStrings)
assets/logo/                      # App icons & branding assets
```

## Versioning

Follows Semantic Versioning (`vMAJOR.MINOR.PATCH`):
- Active version in `app/build.gradle.kts`: **`v0.7.0`** (`versionName: "0.7.0"`, `versionCode: 10`).
- See [CHANGELOG.md](CHANGELOG.md) for release history.

## License

Copyright (c) 2026 Zettt416. **All Rights Reserved.**  
See [LICENSE](LICENSE) for full terms.
