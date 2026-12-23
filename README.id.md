<div align="center">
  <img src="assets/logo/hardcorez-browser-app-icon.svg" alt="Logo Orbit Void HardcorezBrowser" width="108" height="108" />
  <h1>HardcorezBrowser</h1>
  <p>Browser Android berbasis privasi dan keamanan yang ditenagai Mozilla GeckoView, uBlock Origin bawaan, DoH+ECH, serta Mode Tor 1-ketukan, dirancang dengan sistem visual Hardcorez Obsidian &amp; Crimson Press.</p>
  <p><a href="README.md">English</a> · <strong>Bahasa Indonesia</strong> · <a href="GUIDE.id.md">Panduan Pengguna</a> · <a href="CHANGELOG.md">Changelog</a></p>
  <p>
    <img src="https://img.shields.io/badge/Versi-v0.7.0-10B981?style=for-the-badge" alt="Versi v0.7.0" />
    <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26)-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/GeckoView-161-FF7139?style=for-the-badge&logo=mozilla&logoColor=white" alt="GeckoView" />
    <img src="https://img.shields.io/badge/Tor-0.4.9.18-7D4698?style=for-the-badge&logo=torbrowser&logoColor=white" alt="Tor 0.4.9.18" />
    <img src="https://img.shields.io/badge/Lisensi-All_Rights_Reserved-14141B?style=for-the-badge" alt="All Rights Reserved" />
  </p>
</div>

---

## Ringkasan

**HardcorezBrowser** (`com.hardcorez.browser`) adalah browser mobile native berbasis Kotlin + Jetpack Compose dengan kontrol privasi yang transparan, bebas bloatware/telemetri, dan navigasi satu tangan yang ergonomis. Dilengkapi dua mode privasi terpisah, integrasi resmi **uBlock Origin** lewat `WebExtensionController` GeckoView, serta pengaturan fleksibel yang tersimpan langsung di perangkat.

## Fitur Utama

### 1. Dua Mode Privasi Terpisah
- **Mode Seimbang:** Enhanced Tracking Protection (ETP) standar, Total Cookie Protection, Safe Browsing, pemaksaan HTTPS-Only, pembersihan parameter pelacak URL (`utm_*`, `fbclid`, `gclid`, dll.), dan kompatibilitas penuh untuk situs normal maupun media terproteksi.
- **Mode Ekstrem:** Sesi private terisolasi, ETP ketat + perlindungan anti-fingerprinting, pemblokiran pop-up wajib aktif, perlindungan anti-screenshot/rekam layar (`FLAG_SECURE`), dan tidak pernah mencatat riwayat kunjungan.

### 2. DNS Terenkripsi (DoH + ECH), Tor 1-Ketukan & Pertahanan Iklan
- **DNS Terenkripsi (`DoH + ECH`):** Aktif secara default memakai resolver HTTPS IP-literal tanpa bootstrap DNS ISP (`Cloudflare 1.1.1.1`, `Quad9 9.9.9.9`, `AdGuard DNS 94.140.14.14`, atau DNS Sistem mati) lewat `TRR_MODE_ONLY` beserta Encrypted Client Hello.
- **Mode Tor Bawaan 1-Ketukan:** Daemon `tor-android` terintegrasi melalui WebExtension GeckoView fail-closed (`tor-proxy@hardcorez.browser`, aktif di private mode, `proxyDNS: true`, kill-switch blokir saat bootstrap/error, tombol **IP Baru / Sirkuit Baru**, WebRTC & HTTP/3 QUIC dimatikan saat aktif, serta bebas bocor unduhan/riwayat).
- **uBlock Origin** resmi terpasang dan aktif otomatis baik di Mode Seimbang maupun Mode Ekstrem (`extensionsProcessEnabled`).
- Panel **Perisai Privasi** dengan statistik langsung jumlah pelacak diblokir dan parameter pelacak yang dibuang per tab, serta kontrol cepat per situs (`HTTPS-Only`, `Blokir Pop-up`, `Situs Desktop`, `JavaScript`).

### 3. Fitur Browser Standar & Manajemen Memori
- **Pengaturan Fleksibel Lokal:** Ubah bahasa secara langsung (`Indonesia` / `English` tanpa restart), tema (`Sistem`, `Gelap`, `Terang` yang sinkron dengan `prefers-color-scheme` halaman web), pilih posisi bilah alamat (`Bawah` atau `Atas`), default **Brave Search** dengan toggle **Jawaban AI Otomatis (`&summary=1`)** (serta opsi `DuckDuckGo`, `Startpage`, `Google`), pemilih **DNS Terenkripsi (DoH + ECH)**, atur mode saat dibuka, toggle Akses Cepat, penghapus pelacak URL, simpan riwayat, dan konfirmasi sebelum Bakar.
- **Pustaka (Bookmark & Riwayat) + Saran URL:** Bookmark lokal tersimpan aman (tampil di `Akses Cepat`), riwayat sadar-privasi (hanya mencatat di Mode Seimbang saat Tor mati dan jika diaktifkan, serta ludes saat Bakar), serta saran langsung saat mengetik alamat.
- **Menu Cepat (`⋮`), Panduan, Cari di Halaman & Unduhan:** Bookmark 1 ketukan, salin tautan, bagikan lewat Android Share, pencarian teks di halaman via GeckoView `SessionFinder` (`current/total`), pengalihan unduhan file ke Android `DownloadManager` (otomatis diblokir saat Mode Tor aktif agar IP asli tidak bocor), serta panel **Panduan (`?`)** langsung di dalam aplikasi.
- **Tombol Bakar Seketika:** Mengganti semua tab secara atomik ke Halaman Awal bersih, menghapus cookie, cache, data situs, serta riwayat secara instan, dan merotasi sirkuit Tor (`NEWNYM`) bila Tor sedang terhubung.
- **Manajemen Memori Per Tab (`TabMemoryPolicy`):** Tab background otomatis diredam lewat `setActive(false)` + `PRIORITY_DEFAULT`. Maksimal 4 tab terbaru dipertahankan aktif di RAM, selebihnya ditidurkan otomatis dengan menyimpan `SessionState` di memori (`restoreState` saat dibuka kembali) serta merespons tekanan RAM dari sistem lewat `onTrimMemory`.

## Dokumentasi

- [Panduan Pengguna (Bahasa Indonesia)](GUIDE.id.md) — Penjelasan lengkap mode privasi, Perisai Privasi, pengaturan, tombol Bakar, dan manajemen memori tab.
- [User Guide (English)](GUIDE.md)

## Teknologi

- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Engine Browser & Privasi Jaringan:** Mozilla GeckoView (`161.0.20261118180411`) + `WebExtensionController` (`uBlock Origin` & built-in `tor_proxy`), `info.guardianproject:tor-android` (`0.4.9.18.1`)
- **Build System:** Android Gradle Plugin `9.1.0` (built-in Kotlin), Gradle `9.3.1`, R8 minify & resource shrinking (split `arm64-v8a`)
- **Target Platform:** `minSdk = 26` (Android 8.0+), `targetSdk = 37`, `compileSdk = 37.0`
- **Dependensi:** AndroidX Compose, Core KTX, Activity Compose, Lifecycle Runtime, GeckoView, dan `tor-android` (nol library UI, analitik, atau storage eksternal).

## Cara Build & Uji (Windows PowerShell)

### Prasyarat
- JDK 17 atau lebih baru
- Android SDK dengan platform `android-37.0`
- File `local.properties` yang mengarah ke lokasi Android SDK (`sdk.dir=...`)

### Clone, Unit Test, Build APK Release & Lint

```powershell
git clone https://github.com/Zettt416/HardcorezBrowser.git
Set-Location HardcorezBrowser
.\gradlew.bat testDebugUnitTest assembleRelease lintDebug
```

Hasil build APK release `arm64-v8a` tersimpan di:
`app\build\outputs\apk\release\app-arm64-v8a-release.apk`

### Signing Release Opsional (Environment Variable)

Konfigurasi signing membaca variabel lingkungan (tidak pernah di-hardcode) dan otomatis memakai debug keystore jika belum disetel:

```powershell
$env:RELEASE_STORE_FILE = "C:\path\to\keystore.jks"
$env:RELEASE_STORE_PASSWORD = "..."
$env:RELEASE_KEY_ALIAS = "..."
$env:RELEASE_KEY_PASSWORD = "..."
.\gradlew.bat assembleRelease
```

### Install ke Perangkat Android lewat ADB

```powershell
adb install -r app\build\outputs\apk\release\app-arm64-v8a-release.apk
```

## Unduh / APK / Rilis

- **Rilis GitHub:** Belum ada rilis GitHub yang dipublikasikan.
- **OS Minimal:** Android 8.0+ (API 26), arsitektur `arm64-v8a`.
- **Catatan instalasi:** Jika memasang APK hasil build lokal secara *sideload*, aktifkan izin **Instal aplikasi tidak dikenal** (*unknown sources*) di pengaturan Android atau pasang via ADB.

## Struktur Proyek

```text
app/src/main/
├── assets/extensions/tor_proxy/  # Jembatan WebExtension SOCKS5 fail-closed bawaan
├── java/com/hardcorez/browser/
│   ├── MainActivity.kt           # Host tunggal Jetpack Compose
│   ├── browser/                  # BrowserController, BrowserDataStore, BrowserSettings, TabMemoryPolicy
│   ├── engine/                   # GeckoEngine, TorManager, PrivacyMode, UrlSanitizer
│   └── ui/                       # BrowserScreen, Sheets, AppStrings, Theme
└── res/xml/                      # Aturan zero-backup & ekstraksi data Android 12+
app/src/test/                     # Unit test (DataStore, TabMemoryPolicy, TorBootstrapParser, UrlSanitizer, AppStrings)
assets/logo/                      # Ikon aplikasi & aset visual
```

## Versioning

Menggunakan Semantic Versioning (`vMAJOR.MINOR.PATCH`):
- Versi aktif di `app/build.gradle.kts`: **`v0.7.0`** (`versionName: "0.7.0"`, `versionCode: 10`).
- Lihat [CHANGELOG.md](CHANGELOG.md) untuk riwayat rilis.

## Lisensi

Hak Cipta (c) 2026 Zettt416. **All Rights Reserved (Seluruh Hak Cipta Dilindungi).**  
Lihat [LICENSE](LICENSE) untuk ketentuan lengkap.
