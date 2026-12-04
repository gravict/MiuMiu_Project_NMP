# Tukangku

## Tentang Aplikasi

Tukangku adalah aplikasi Android berbasis Kotlin dan XML Views yang dirancang untuk mempertemukan pelanggan dengan penyedia jasa tukang berdasarkan kategori keahlian dan lokasi terdekat. Aplikasi menggunakan multi-activity dan fragment dengan komunikasi data ke backend PHP dan database MySQL melalui Volley serta parsing JSON dengan Gson.

## Fitur Aplikasi

### Fitur Pelanggan
1. Registrasi dan login akun pelanggan dengan validasi format email dan tautan Google Maps untuk penentuan koordinat lokasi.
2. Pencarian tukang pada halaman Beranda dengan filter kategori keahlian, filter status ketersediaan, pencarian nama, serta pengurutan berdasarkan jarak terdekat, tarif termurah, dan rating tertinggi.
3. Halaman detail tukang untuk melihat profil, tarif dasar, lama pengalaman, rata-rata rating, daftar portofolio (foto sebelum dan sesudah), ulasan pelanggan, serta tombol untuk membuka lokasi tukang di Google Maps.
4. Pemesanan jasa tukang dengan pengisian tanggal mulai, estimasi durasi kerja, tautan lokasi kerja Google Maps, deskripsi pekerjaan, pilihan metode pembayaran (Tunai atau Transfer), dan perhitungan estimasi total biaya.
5. Pemantauan pesanan untuk melihat daftar pesanan dan detail pesanan, meliputi status pesanan, persentase progres, laporan harian beserta foto progres, tombol pelunasan pembayaran, tombol hubungi tukang melalui WhatsApp, tombol buka lokasi kerja, persetujuan penyelesaian pekerjaan, serta pengiriman ulasan dan rating.
6. Pengelolaan profil pelanggan untuk melihat dan mengubah data diri serta alamat Google Maps, dan keluar dari akun.

### Fitur Tukang
1. Registrasi dan login akun tukang dengan pemilihan kategori keahlian, lama pengalaman, tarif dasar, bio, dan tautan Google Maps.
2. Halaman pesanan masuk untuk melihat permintaan pesanan yang menunggu konfirmasi, mengatur status ketersediaan menerima pesanan, mengurutkan pesanan masuk berdasarkan jarak terdekat, tarif termahal, atau tanggal terdekat, serta menerima atau menolak pesanan. Satu tukang dibatasi hanya dapat menangani satu pesanan aktif pada satu waktu.
3. Halaman pekerjaan aktif untuk memantau detail pesanan yang sedang dikerjakan, membuka lokasi kerja di Google Maps, menghubungi pelanggan melalui WhatsApp, memperbarui persentase progres pekerjaan hingga 100%, menambahkan laporan harian dengan foto langsung dari kamera, serta mengonfirmasi pembayaran lunas dari pelanggan.
4. Halaman profil tukang untuk melihat informasi profil, ringkasan total pendapatan dan jumlah pekerjaan selesai, riwayat pekerjaan beserta ulasan, daftar portofolio, menambah portofolio baru dengan foto sebelum dan sesudah dari galeri, mengubah profil tukang, dan keluar dari akun.

## Cara Menjalankan

### Prasyarat
- Android Studio dengan dukungan Gradle dan Android SDK (minimal API 26, target API 37).
- Perangkat Android fisik atau emulator Android dengan koneksi internet aktif.
- Server web PHP dan database MySQL (opsional jika ingin menjalankan backend secara lokal; secara default aplikasi sudah terhubung ke endpoint backend yang tersedia).

### Langkah Menjalankan Aplikasi Android
1. Buka folder proyek MiuMiu_Project_NMP menggunakan Android Studio.
2. Tunggu hingga proses Gradle Sync selesai dan seluruh dependensi terunduh.
3. Hubungkan perangkat Android melalui USB Debugging atau jalankan Android Emulator.
4. Klik tombol Run untuk memasang dan menjalankan aplikasi di perangkat atau emulator.
5. Gunakan halaman registrasi untuk membuat akun Pelanggan atau Tukang baru, atau masuk menggunakan akun yang sudah terdaftar.

### Langkah Menjalankan Backend Secara Lokal (Opsional)
1. Impor file backend/db_jasa_tukang.sql ke dalam server database MySQL.
2. Salin seluruh file PHP dari folder backend/php ke direktori web server lokal (misalnya htdocs pada XAMPP atau Laragon).
3. Sesuaikan konfigurasi koneksi database (servername, username, password, dbname) pada file PHP sesuai pengaturan server lokal Anda.
4. Ubah URL endpoint pada kode aplikasi Android jika ingin mengarahkannya ke alamat server lokal Anda, lalu jalankan ulang aplikasi.

## Batasan Penggunaan AI

Dalam pengembangan proyek Tukangku, penggunaan alat bantu berbasis AI dibatasi secara wajar sebagai pendukung proses belajar dan pengembangan, dengan ketentuan sebagai berikut:
1. AI digunakan hanya untuk membantu memahami konsep, mencari referensi perbaikan bug atau error, melakukan pengecekan konsistensi kode sesuai dengan materi, serta membantu menyusun dokumentasi seperti file README ini.
2. Seluruh perancangan aplikasi, alur bisnis, struktur database, antarmuka pengguna, dan penulisan logika inti tetap dipahami, disesuaikan, diuji, dan dipertanggungjawabkan oleh anggota tim pengembang.
3. Kode atau library di luar materi yang diajarkan di kelas tidak digunakan secara langsung tanpa penyesuaian ke komponen dasar yang telah dipelajari dalam mata kuliah Native Mobile Programming.
4. Hasil pengujian fitur pada emulator maupun perangkat fisik tetap diverifikasi secara manual oleh pengembang sebelum proyek diselesaikan.
