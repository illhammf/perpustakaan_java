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
- 📚 Manajemen buku (judul, penulis, stok, deskripsi)
- 👤 Manajemen user & role
- 🔄 Transaksi peminjaman & pengembalian
- ⏱️ Perhitungan denda otomatis  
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
perpustakaan_java/
│
├── library/
│ ├── src/main/java/com/library/
│ │ ├── controller/ # Controller JavaFX
│ │ ├── dao/ # Data Access Object
│ │ ├── model/ # Entity / Model
│ │ ├── service/ # Business Logic
│ │ ├── config/ # Konfigurasi Database
│ │ └── util/ # Utility (Dialog, Session)
│ │
│ └── src/main/resources/
│ ├── view/ # File FXML
│ ├── assets/ # Gambar & icon
│ └── css/ # Styling JavaFX
│
└── README.md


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
1. Clone repository:
   ```bash
   git clone https://github.com/illhammf/perpustakaan_java.git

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
1. Clone repository:
   ```bash
   git clone https://github.com/illhammf/perpustakaan_java.git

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
1. Clone repository:
   ```bash
   git clone https://github.com/illhammf/perpustakaan_java.git
2. Import database menggunakan file SQL
3. Sesuaikan konfigurasi database di:
    ```bash
    com.library.config.Db
4. Jalankan aplikasi melalui App.java
5. Login menggunakan akun contoh:
- Admin : admin / admin
- Pustakawan : pustaka / pustaka
- Mahasiswa : mhs001 / mhs001

📌 Catatan
Password disimpan tanpa hashing (sesuai kebutuhan proyek akademik)
Fokus utama proyek ini adalah logika sistem, bukan keamanan produksi
Proyek ini cocok sebagai contoh penerapan:
- JavaFX
- JDBC
- Transaksi database
- Sistem informasi berbasis role

---

✨ Penutup
Sistem Informasi Perpustakaan Kampus ini diharapkan dapat menjadi contoh implementasi aplikasi desktop berbasis JavaFX yang terstruktur, fungsional, dan mudah dikembangkan lebih lanjut.

📖 “Teknologi mempermudah proses, sistem yang baik mempermudah manusia.”