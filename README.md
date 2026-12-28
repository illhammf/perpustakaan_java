# 📚 Sistem Informasi Perpustakaan Kampus (JavaFX)

Sistem Informasi Perpustakaan Kampus adalah aplikasi desktop berbasis **JavaFX** yang dirancang untuk membantu pengelolaan data perpustakaan secara terkomputerisasi.  
Sistem ini mendukung pengelolaan **user**, **buku**, dan **transaksi peminjaman** dengan mekanisme denda keterlambatan berbasis waktu.

Proyek ini dikembangkan sebagai **Proyek Akhir Mata Kuliah**, dengan fokus pada penerapan konsep **OOP, MVC, Database Relasional, dan Transaksi SQL**.

---

## 🎯 Tujuan Pengembangan
- Menggantikan proses manual pengelolaan perpustakaan
- Mempermudah administrasi data buku dan user
- Mengontrol transaksi peminjaman dan pengembalian buku
- Menerapkan perhitungan denda keterlambatan secara otomatis
- Menyediakan sistem multi-role (Admin, Pustakawan, Mahasiswa)

---

## 👥 Role & Hak Akses
Sistem ini memiliki **3 jenis pengguna**:

### 1️⃣ Admin
- Mengelola data user (tambah, edit, hapus)
- Mengatur role pengguna
- Melihat dan mengelola data peminjaman
- Mengubah tanggal pinjam & jatuh tempo

### 2️⃣ Pustakawan
- Mengelola data buku (CRUD)
- Melihat daftar peminjaman aktif
- Mengedit tanggal pinjam & jatuh tempo
- Melakukan proses pengembalian buku
- Sistem otomatis menghitung denda keterlambatan

### 3️⃣ Mahasiswa
- Melihat katalog buku
- Melakukan peminjaman buku
- Melihat status & riwayat peminjaman
- Melihat denda jika terjadi keterlambatan

---

## ⚙️ Fitur Utama
- 🔐 Autentikasi & session login
- 📚 Manajemen buku (judul, penulis, stok, ISBN, penerbit, tahun terbit, kategori, cover, deskripsi)
- 👤 Manajemen user & role
- 🔄 Transaksi peminjaman & pengembalian (buku yang sama tidak bisa dipinjam dobel)
- ⏱️ Perhitungan denda otomatis, sama untuk semua role dan terlihat selama buku belum kembali  
  > **Denda = jumlah hari terlambat × Rp 2.000**
- 🗓️ Edit tanggal pinjam & jatuh tempo
- 📊 Status pinjaman: `DIPINJAM`, `TERLAMBAT`, `DIKEMBALIKAN`
- 🎨 Antarmuka modern menggunakan JavaFX + CSS

---

## 🛠️ Teknologi yang Digunakan
- **Bahasa Pemrograman** : Java  
- **GUI Framework** : JavaFX  
- **Database** : PostgreSQL  
- **Arsitektur** : MVC (Model – View – Controller)  
- **Build Tool** : Maven  
- **IDE** : Visual Studio Code  
- **Version Control** : Git & GitHub  

---

## 🗂️ Struktur Project
```text
perpustakaan_java/
├── README.md
├── docs/
│   ├── INSTALASI.md                 # Panduan instalasi lengkap
│   ├── perpustakaan_kampus.sql      # Struktur tabel + data contoh
│   └── ...                          # SKPL dan poster
└── library/
    ├── pom.xml
    └── src/
        ├── main/java/com/library/
        │   ├── App.java             # Titik masuk, jalankan file ini
        │   ├── LibraryApp.java      # Membuka jendela JavaFX
        │   ├── Session.java         # User yang sedang login
        │   ├── config/              # Koneksi database
        │   ├── controller/          # Controller tiap halaman
        │   ├── dao/                 # Query ke database
        │   ├── model/               # Book, Loan, Role, User
        │   ├── service/             # Validasi dan logika bisnis
        │   └── util/                # Dialog, denda, cover buku
        ├── main/resources/
        │   ├── db.properties.example  # Contoh pengaturan database
        │   └── com/library/
        │       ├── assets/          # Gambar dan cover buku
        │       └── view/            # FXML dan CSS
        └── test/java/com/library/   # Test otomatis
```

---

## 🧠 Konsep Database
- Relasi **One-to-Many**
  - `roles → users`
  - `users → loans`
  - `books → loans`
- Foreign key & constraint diterapkan
- Transaksi SQL digunakan untuk:
  - Peminjaman buku
  - Pengembalian buku
  - Update stok secara aman
- Denda dihitung berdasarkan selisih tanggal (`due_date`)

---

## 🚀 Cara Menjalankan Aplikasi

**Yang harus disiapkan:** Git, JDK 17 atau lebih baru, Maven, dan PostgreSQL.
Belum punya, atau ada error? Ikuti [panduan instalasi lengkap](docs/INSTALASI.md).

1. **Clone repository** (versi terbaru ada di branch `tambah_logika_loan`):
   ```bash
   git clone -b tambah_logika_loan https://github.com/illhammf/perpustakaan_java.git
   cd perpustakaan_java
   ```
2. **Buat database dan import datanya:**
   ```bash
   psql -U postgres -c "CREATE DATABASE perpustakaan_kampus"
   psql -U postgres -d perpustakaan_kampus -f docs/perpustakaan_kampus.sql
   ```
3. **Atur koneksi database:** salin file contoh, lalu isi `db.password` dengan password PostgreSQL kamu.
   ```bash
   cp library/src/main/resources/db.properties.example library/src/main/resources/db.properties
   ```
4. **Jalankan aplikasi:**
   ```bash
   cd library
   mvn javafx:run
   ```
   Atau buka `App.java` di VS Code, lalu klik **Run**.
5. **Login dengan akun contoh:**

   | Role | Username | Password |
   |---|---|---|
   | Admin | `admin` | `admin` |
   | Pustakawan | `pustaka` | `pustaka` |
   | Mahasiswa | `mhs001` | `mhs001` |

---

## 📌 Catatan
- Password disimpan tanpa hashing (sesuai kebutuhan proyek akademik)
- Fokus utama proyek ini adalah logika sistem, bukan keamanan produksi

Proyek ini cocok sebagai contoh penerapan:
- JavaFX
- JDBC
- Transaksi database
- Sistem informasi berbasis role

---

## ✨ Penutup
Sistem Informasi Perpustakaan Kampus ini diharapkan dapat menjadi contoh implementasi aplikasi desktop berbasis JavaFX yang terstruktur, fungsional, dan mudah dikembangkan lebih lanjut.

# ***📖 “Teknologi mempermudah proses, sistem yang baik mempermudah manusia.”***