<div align="center">
  <h1>HardcorezBrowser — Panduan Pengguna</h1>
  <p><a href="GUIDE.md">English</a> · <strong>Bahasa Indonesia</strong> · <a href="README.id.md">Kembali ke README</a></p>
</div>

---

## 1. Mengenal Antarmuka Browser

HardcorezBrowser menempatkan kontrol navigasi dan privasi dalam dock dua baris (di bagian bawah secara default agar nyaman dijangkau jempol, atau dapat dipindahkan ke atas lewat Pengaturan):

- **Bilah Alamat:**
  - **Ikon Perisai (Kiri):** Membuka **Perisai Privasi** beserta hitungan langsung pelacak yang diblokir dan parameter URL yang dibuang pada tab aktif.
  - **Kolom URL (Tengah):** Menampilkan host halaman dan indikator gembok/peringatan HTTPS. Ketuk untuk mengetik domain atau kata kunci pencarian serta melihat saran langsung dari bookmark dan riwayat.
  - **Muat Ulang / Hentikan & Menu Cepat (`⋮`, Kanan):** Muat ulang atau hentikan pemuatan halaman, atau buka **Menu Cepat**.
- **Bilah Navigasi:**
  - **Kembali / Maju:** Navigasi riwayat tab (menekan Kembali di halaman paling awal sebuah situs mengembalikan tab ke Halaman Awal).
  - **Pil Mode (`Seimbang` / `Ekstrem`):** Beralih mode privasi dengan cepat.
  - **Penghitung Tab (`N`):** Membuka panel **Tab** untuk berpindah tab, melihat tab yang sedang tidur (`Sleep`), atau membuat tab baru Seimbang/Ekstrem.
  - **Tombol Bakar (Ikon Api):** Menutup semua tab dan menghapus cookie, cache, data situs, serta riwayat kunjungan seketika.

---

## 2. Mode Privasi: Seimbang vs Ekstrem

Beralih mode kapan saja dari **Halaman Awal**, pil mode di **Bilah Navigasi**, atau lewat **Perisai Privasi**:

| Fitur | Mode Seimbang | Mode Ekstrem |
| --- | --- | --- |
| **Isolasi Sesi** | Konteks browsing standar | Sesi privat terisolasi |
| **Perlindungan Pelacakan** | Mozilla ETP Standar + Total Cookie Protection | ETP Ketat + Anti-fingerprinting |
| **Pemblokir Iklan & Pelacak** | **uBlock Origin** bawaan | **uBlock Origin** bawaan |
| **Pembersih Parameter URL** | Menghapus query pelacak (`utm_*`, `fbclid`, `gclid`, dll.) bila aktif | Mengikuti pengaturan pembersih URL |
| **Anti-Screenshot / Rekam Layar** | Nonaktif | `FLAG_SECURE` aktif otomatis |
| **Blokir Pop-up** | Dapat diatur | Selalu diblokir |
| **Pencatatan Riwayat Lokal** | Disimpan hanya bila diaktifkan di Pengaturan | Tidak pernah dicatat |

> **Tips:** Saat membuka tab baru, Anda bisa memilih **Tab Seimbang** atau **Tab Ekstrem** secara spesifik, dan setiap tab menampilkan lencana modenya di panel Tab.

---

## 3. Perisai Privasi, DoH+ECH, Mode Tor & uBlock Origin

Ketuk ikon **Perisai** di sebelah bilah alamat untuk membuka **Perisai Privasi**:

1. Pantau metrik **Pelacak Diblokir** dan **Parameter Dihapus** untuk tab aktif.
2. Cek status ekstensi **uBlock Origin** (`Aktif`, `Memasang...`, atau `Ulangi` jika inisialisasi sempat gagal).
3. Kelola **DNS Terenkripsi (DoH + ECH)** & **Mode Tor 1-Ketukan (Anonim)**:
   - Secara default, browsing harian memakai **DoH + ECH** (`Cloudflare 1.1.1.1`) untuk menembus blokir DNS ISP tanpa melambatkan koneksi.
   - Aktifkan **Mode Tor** untuk merutekan seluruh trafik dan DNS (`proxyDNS: true`) lewat daemon Tor bawaan. Bersifat **fail-closed** (trafik ditahan selama bootstrap/error agar tidak bocor); WebRTC & HTTP/3 QUIC dimatikan selama Tor aktif, pencatatan riwayat dihentikan, dan unduhan langsung via `DownloadManager` Android diblokir.
   - Saat terhubung, ketuk **IP Baru (Sirkuit Baru)** untuk merotasi sirkuit keluar Tor (`NEWNYM`).
4. Atur proteksi langsung:
   - **HTTPS-Only:** Memaksa koneksi aman HTTPS bila tersedia.
   - **Blokir Pop-up:** Mencegah jendela pop-up yang mengganggu (menampilkan notifikasi dengan tombol **Buka** jika Anda ingin mengizinkan pop-up tertentu).
   - **Situs Desktop:** Meminta tampilan versi desktop pada tab aktif.
   - **JavaScript:** Mematikan atau menyalakan JavaScript pada sesi tab aktif.

---

## 4. Menu Cepat (`⋮`), Pustaka, Cari di Halaman & Unduhan

Ketuk ikon **`⋮`** di samping bilah alamat:

- **Aksi Cepat (saat halaman terbuka):**
  - **Bookmark / Tersimpan:** Simpan atau hapus halaman aktif dari daftar bookmark lokal.
  - **Salin:** Menyalin tautan aktif ke clipboard Android.
  - **Bagikan:** Membuka dialog Share Android berisi judul dan URL halaman.
  - **Cari:** Membuka bilah **Cari di Halaman** berbasis GeckoView `SessionFinder` lengkap dengan penghitung hasil `saat ini/total` (`Atas` / `Bawah`).
- **Situs Desktop:** Mengaktifkan atau menonaktifkan tampilan desktop untuk tab saat ini.
- **Bookmark & Riwayat (`Pustaka`):**
  - Beralih antara tab **Bookmark** dan **Riwayat** serta menyaring keduanya secara langsung lewat kolom pencarian.
  - Simpan halaman aktif langsung dari header Pustaka, buka item di tab saat ini atau tab baru, maupun hapus item riwayat tertentu/semuanya.
- **Unduhan:** Melihat daftar file yang diunduh pada sesi ini, membersihkan daftar aplikasi, atau langsung membuka **Unduhan Android**.
- **Panduan (`?`):** Membuka panel **Panduan Pengguna** langsung di dalam aplikasi (mengikuti bahasa Indonesia/Inggris yang dipilih).
- **Pengaturan:** Membuka seluruh kustomisasi browser.

---

## 5. Pengaturan Fleksibel & Ganti Bahasa Langsung

Buka **Pengaturan** dari tombol gerigi di Halaman Awal, Menu Cepat, atau Perisai Privasi:

- **Bahasa (`Indonesia` / `English`):** Mengubah bahasa seluruh menu, label, Halaman Awal, Perisai Privasi, Pengaturan, Pustaka, Unduhan, dan Panduan di dalam aplikasi **seketika** tanpa perlu restart atau menutup tab yang terbuka.
- **Tema (`Sistem` / `Gelap` / `Terang`):** Mengubah tampilan antarmuka aplikasi sekaligus menyinkronkan `prefers-color-scheme` ke halaman web.
- **Bilah Alamat (`Bawah` / `Atas`):** Pilih bilah di bawah untuk kenyamanan satu tangan atau di atas untuk tata letak klasik.
- **Mesin Pencari (`Brave Search`, `DuckDuckGo`, `Startpage`, `Google`):** Tentukan mesin pencari utama saat mengetik kata kunci di bilah alamat. Default **Brave Search** dilengkapi toggle **Jawaban AI Otomatis (`&summary=1`)** tanpa login/API key.
- **DNS Terenkripsi (`DoH + ECH`):** Pilih `Cloudflare 1.1.1.1` (default), `Quad9 9.9.9.9`, `AdGuard DNS`, atau `DNS Sistem (Mati)`. Otomatis dialihkan ke Tor saat Mode Tor aktif.
- **Mode Awal (`Seimbang` / `Ekstrem`):** Tentukan mode privasi default saat HardcorezBrowser baru dibuka.
- **Toggle Lainnya:**
  - **Bookmark Halaman Awal:** Tampilkan atau sembunyikan kartu Akses Cepat di Halaman Awal.
  - **Hapus Pelacak URL:** Buang parameter pelacak sebelum halaman dimuat.
  - **Simpan Riwayat Seimbang:** Atur apakah kunjungan Mode Seimbang dicatat secara lokal (Mode Ekstrem tidak pernah mencatat riwayat).
  - **Konfirmasi Bakar:** Tampilkan dialog konfirmasi sebelum memusnahkan semua sesi (matikan jika ingin tombol Bakar langsung mengeksekusi tanpa konfirmasi).
- **Reset Default:** Mengembalikan seluruh pengaturan ke bawaan awal dalam satu ketukan.

---

## 6. Tombol Bakar & Manajemen RAM Per Tab

### Tombol Bakar Seketika
Mengetuk tombol **Api** (atau **Bakar Semua** di panel Tab) mengganti tab secara atomik ke Halaman Awal bersih, menutup semua tab lama, merotasi sirkuit Tor (`NEWNYM`) bila Tor sedang terhubung, dan memerintahkan `StorageController` GeckoView untuk menghapus cookie, cache, data situs, serta riwayat kunjungan—sementara bookmark dan pengaturan Anda tetap aman.

### Kebijakan Memori Per Tab (`TabMemoryPolicy`)
- Tab di latar belakang otomatis diredam (`setActive(false)` dan `PRIORITY_DEFAULT`) agar tidak menguras baterai atau CPU.
- Maksimal **4 tab terbaru** tetap aktif di RAM untuk perpindahan seketika.
- Tab latar belakang yang lebih lama otomatis **ditidurkan** (ditandai lencana `Tidur` di panel Tab) dengan menyimpan `SessionState` di memori dan menutup sesi engine-nya, lalu dipulihkan otomatis (`restoreState`) saat Anda membuka tab tersebut kembali.
- Saat Android mengalami tekanan memori (`onTrimMemory`), tab latar belakang melepaskan memori secara agresif untuk menjaga tab aktif tetap stabil.
