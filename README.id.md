<div align="center">
  <img src="assets/logo/hardcorez-browser-app-icon.svg" alt="Logo Orbit Void HardcorezBrowser" width="108" height="108" />
  <h1>HardcorezBrowser</h1>
  <p>Browser Android berbasis privasi dan keamanan yang ditenagai Mozilla GeckoView serta uBlock Origin bawaan, dirancang dengan sistem visual Hardcorez Obsidian &amp; Crimson Press.</p>
  <p><a href="README.md">English</a> · <strong>Bahasa Indonesia</strong> · <a href="GUIDE.id.md">Panduan Pengguna</a></p>
  <p>
    <img src="https://img.shields.io/badge/Versi-v0.6.0-10B981?style=for-the-badge" alt="Versi v0.6.0" />
    <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26)-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/GeckoView-161-FF7139?style=for-the-badge&logo=mozilla&logoColor=white" alt="GeckoView" />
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

### 2. Pertahanan Iklan & Pelacak Bawaan
- **uBlock Origin** resmi terpasang dan aktif otomatis baik di Mode Seimbang maupun Mode Ekstrem (`extensionsProcessEnabled`).
- Panel **Perisai Privasi** dengan statistik langsung jumlah pelacak diblokir dan parameter pelacak yang dibuang per tab, serta kontrol cepat per situs (`HTTPS-Only`, `Blokir Pop-up`, `Situs Desktop`, `JavaScript`).

### 3. Fitur Browser Standar & Manajemen Memori
- **Pengaturan Fleksibel Lokal:** Ubah bahasa secara langsung (`Indonesia` / `English` tanpa restart), tema (`Sistem`, `Gelap`, `Terang` yang sinkron dengan `prefers-color-scheme` halaman web), pilih posisi bilah alamat (`Bawah` atau `Atas`), pilih mesin pencari (`DuckDuckGo`, `Startpage`, `Brave Search`, `Google`), atur mode saat dibuka, toggle Akses Cepat, penghapus pelacak URL, simpan riwayat, dan konfirmasi sebelum Bakar.
- **Pustaka (Bookmark & Riwayat) + Saran URL:** Bookmark lokal tersimpan aman (tampil di `Akses Cepat`), riwayat sadar-privasi (hanya mencatat di Mode Seimbang jika diaktifkan, dan ludes saat Bakar), serta saran langsung saat mengetik alamat.
- **Menu Cepat (`⋮`), Panduan, Cari di Halaman & Unduhan:** Bookmark 1 ketukan, salin tautan, bagikan lewat Android Share, pencarian teks di halaman via GeckoView `SessionFinder` (`current/total`), pengalihan unduhan file ke Android `DownloadManager`, serta panel **Panduan (`?`)** langsung di dalam aplikasi.
- **Tombol Bakar Seketika:** Menutup semua tab dan menghapus cookie, cache, data situs, serta riwayat secara instan.
- **Manajemen Memori Per Tab (`TabMemoryPolicy`):** Tab background otomatis diredam lewat `setActive(false)` + `PRIORITY_DEFAULT`. Maksimal 4 tab terbaru dipertahankan aktif di RAM, selebihnya ditidurkan otomatis dengan menyimpan `SessionState` di memori (`restoreState` saat dibuka kembali) serta merespons tekanan RAM dari sistem lewat `onTrimMemory`.

## Dokumentasi

- [Panduan Pengguna (Bahasa Indonesia)](GUIDE.id.md) — Penjelasan lengkap mode privasi, Perisai Privasi, pengaturan, tombol Bakar, dan manajemen memori tab.
- [User Guide (English)](GUIDE.md)

## Teknologi

- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Engine Browser:** Mozilla GeckoView (`161.0.20261118180411`) + `WebExtensionController` (`uBlock Origin`)
- **Build System:** Android Gradle Plugin `9.1.0` (built-in Kotlin), Gradle `9.3.1`, R8 minify & resource shrinking (split `arm64-v8a`)
- **Target Platform:** `minSdk = 26` (Android 8.0+), `targetSdk = 37`, `compileSdk = 37.0`
- **Dependensi:** Nol library UI/storage eksternal tambahan di luar AndroidX Compose, Core KTX, Activity Compose, Lifecycle Runtime, dan GeckoView.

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
app/src/main/java/com/hardcorez/browser/
├── MainActivity.kt               # Host tunggal Jetpack Compose
├── browser/                      # BrowserController, BrowserDataStore, BrowserSettings, TabMemoryPolicy
├── engine/                       # GeckoEngine, PrivacyMode, UrlSanitizer
└── ui/                           # BrowserScreen, Sheets, AppStrings, Theme
app/src/test/                     # Unit test (DataStore, TabMemoryPolicy, UrlSanitizer, AppStrings)
assets/logo/                      # Ikon aplikasi & aset visual
```

## Versioning

Menggunakan Semantic Versioning (`vMAJOR.MINOR.PATCH`):
- Versi aktif di `app/build.gradle.kts`: **`v0.6.0`** (`versionName: "0.6.0"`, `versionCode: 9`).

## Lisensi

Hak Cipta (c) 2026 Zettt416. **All Rights Reserved (Seluruh Hak Cipta Dilindungi).**  
Lihat [LICENSE](LICENSE) untuk ketentuan lengkap.
