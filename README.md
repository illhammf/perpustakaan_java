# Sistem Informasi Perpustakaan Kampus

Aplikasi desktop berbasis **JavaFX** dan **PostgreSQL** untuk mengelola perpustakaan kampus: data buku, data user,
peminjaman, pengembalian, dan denda keterlambatan. Setiap pengguna masuk ke dashboard yang berbeda sesuai perannya,
yaitu Admin, Pustakawan, atau Mahasiswa.

Proyek ini adalah tugas akhir kolaborasi tiga mata kuliah: Pemrograman Berorientasi Objek (PBO), Basis Data, dan
Rekayasa Perangkat Lunak (RPL).

## Daftar Isi

- [Tampilan Aplikasi](#tampilan-aplikasi)
- [Fitur per Role](#fitur-per-role)
- [Aturan Peminjaman dan Denda](#aturan-peminjaman-dan-denda)
- [Teknologi](#teknologi)
- [Cara Menjalankan](#cara-menjalankan)
- [Akun Contoh](#akun-contoh)
- [Arsitektur](#arsitektur)
- [Struktur Project](#struktur-project)
- [Database](#database)
- [Testing](#testing)
- [Keterbatasan](#keterbatasan)
- [Dokumen Pendukung](#dokumen-pendukung)

## Tampilan Aplikasi

### Login

| Halaman Login |
|:---:|
| ![Halaman login](docs/screenshots/01_login.png) |
| Satu halaman login untuk semua role. Setelah berhasil, pengguna langsung diarahkan ke dashboard miliknya. |

### Admin

| Dashboard Admin |
|:---:|
| ![Dashboard admin](docs/screenshots/02_dashboard_admin.png) |
| Mengelola user dan memantau semua peminjaman aktif dalam satu halaman. |

### Pustakawan

| Manajemen Buku | Pengembalian Buku |
|:---:|:---:|
| ![Manajemen buku](docs/screenshots/03_dashboard_pustakawan.png) | ![Pengembalian buku](docs/screenshots/04_dashboard_pustakawan_pengebalian.png) |
| Cari, tambah, edit, dan hapus buku. | Daftar pinjaman aktif lengkap dengan denda dan keterangan telat. |

### Mahasiswa

| Koleksi Buku | Cari Buku |
|:---:|:---:|
| ![Koleksi buku](docs/screenshots/05_dashboard_mahasiswa.png) | ![Cari buku](docs/screenshots/06_cari_buku.png) |
| Katalog buku beserta cover dan sisa stok. | Pencarian berdasarkan judul atau penulis. |

| Pinjam Buku | Pinjaman Saya | Kembalikan Buku |
|:---:|:---:|:---:|
| ![Pinjam buku](docs/screenshots/07_pinjam_buku.png) | ![Pinjaman saya](docs/screenshots/08_pinjaman_saya.png) | ![Kembalikan buku](docs/screenshots/09_kembalikan_buku.png) |
| Konfirmasi sebelum meminjam. | Riwayat, status, dan denda pinjaman. | Pengembalian dari daftar pinjaman. |

## Fitur per Role

| Fitur | Admin | Pustakawan | Mahasiswa |
|---|:---:|:---:|:---:|
| Login dan logout | Ya | Ya | Ya |
| Tambah, edit, hapus, dan cari user | Ya | - | - |
| Mengatur role user | Ya | - | - |
| Tambah, edit, hapus, dan cari buku | - | Ya | - |
| Melihat katalog dan detail buku | - | - | Ya |
| Meminjam buku | - | - | Ya |
| Melihat riwayat pinjaman sendiri | - | - | Ya |
| Melihat semua pinjaman aktif | Ya | Ya | - |
| Mengubah tanggal pinjam dan jatuh tempo | Ya | Ya | - |
| Memproses pengembalian | Ya | Ya | Pinjaman sendiri |

Data buku yang bisa diisi pustakawan: judul, penulis, stok, ISBN, penerbit, tahun terbit, kategori, gambar cover, dan deskripsi.

## Aturan Peminjaman dan Denda

- Lama peminjaman **7 hari**, jatuh temponya dihitung otomatis.
- Buku hanya bisa dipinjam kalau stoknya masih ada.
- Buku yang sama tidak bisa dipinjam lagi sebelum dikembalikan.
- Stok berkurang saat buku dipinjam dan bertambah saat dikembalikan.
- User yang masih punya pinjaman aktif tidak bisa dihapus.

**Denda = jumlah hari terlambat x Rp2.000**, berlaku sama untuk semua role. Contohnya, buku yang kembali 3 hari setelah
jatuh tempo dikenai denda Rp6.000. Selama buku belum kembali, denda yang tampil terus bertambah tiap hari.

| Status | Arti |
|---|---|
| `DIPINJAM` | Buku sedang dipinjam dan belum lewat jatuh tempo |
| `TERLAMBAT` | Buku belum kembali dan sudah lewat jatuh tempo |
| `DIKEMBALIKAN` | Buku sudah kembali, denda (jika ada) tersimpan permanen |

## Teknologi

| Bagian | Yang dipakai |
|---|---|
| Bahasa | Java 17 |
| Antarmuka | JavaFX 21 (FXML dan CSS) |
| Database | PostgreSQL |
| Akses database | JDBC |
| Build tool | Maven |
| Testing | JUnit 5 |

## Cara Menjalankan

**Yang harus disiapkan:** Git, JDK 17 atau lebih baru, Maven, dan PostgreSQL. JavaFX tidak perlu diunduh sendiri.

Kalau ada yang belum terpasang atau muncul error, ikuti [panduan instalasi lengkap](docs/INSTALASI.md).

**1. Clone repository**

```bash
git clone https://github.com/illhammf/perpustakaan_java.git
cd perpustakaan_java
```

**2. Buat database dan import datanya**

```bash
psql -U postgres -c "CREATE DATABASE perpustakaan_kampus"
psql -U postgres -d perpustakaan_kampus -f docs/perpustakaan_kampus.sql
```

File SQL ini menghapus lalu membuat ulang tabelnya, jadi jangan dijalankan di database yang datanya masih dipakai.

**3. Atur koneksi database**

```bash
cp library/src/main/resources/db.properties.example library/src/main/resources/db.properties
```

Buka `db.properties`, lalu isi `db.password` dengan password PostgreSQL kamu. File ini tidak ikut ter-push ke GitHub.

**4. Jalankan aplikasi**

```bash
cd library
mvn javafx:run
```

Kalau memakai VS Code, buka [`App.java`](library/src/main/java/com/library/App.java), lalu klik **Run**.

## Akun Contoh

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Pustakawan | `pustaka` | `pustaka123` |
| Mahasiswa | `mhs001` | `mhs123` |

## Arsitektur

Aplikasi memakai pola **MVC** dengan lapisan service dan DAO, sehingga tampilan, aturan bisnis, dan query database tidak tercampur.

```mermaid
flowchart LR
    V["View<br/>FXML + CSS"] --> C["Controller"]
    C --> S["Service<br/>validasi dan aturan"]
    S --> D["DAO<br/>query SQL"]
    D --> P[("PostgreSQL")]
```

| Lapisan | Tugas |
|---|---|
| View | Tata letak dan style halaman |
| Controller | Menanggapi klik dan input, lalu menampilkan hasilnya |
| Service | Memeriksa data dan menjalankan aturan bisnis |
| DAO | Membaca dan menulis data ke PostgreSQL |
| Model | Bentuk data: `User`, `Role`, `Book`, `Loan` |

Peminjaman, pengembalian, dan penghapusan user dijalankan sebagai **transaksi SQL**. Kalau salah satu langkah gagal,
semuanya dibatalkan, sehingga stok dan data pinjaman tetap cocok.

## Struktur Project

```text
perpustakaan_java/
├── README.md
├── docs/
│   ├── INSTALASI.md                   # Panduan instalasi lengkap
│   ├── perpustakaan_kampus.sql        # Struktur tabel dan data contoh
│   ├── screenshots/                   # Gambar untuk README
│   └── ...                            # SKPL dan poster
└── library/
    ├── pom.xml
    └── src/
        ├── main/java/com/library/
        │   ├── App.java               # Titik masuk, jalankan file ini
        │   ├── LibraryApp.java        # Membuka jendela JavaFX
        │   ├── Session.java           # User yang sedang login
        │   ├── config/                # Koneksi dan transaksi database
        │   ├── controller/            # Logika tiap halaman
        │   ├── dao/                   # Query ke database
        │   ├── model/                 # Bentuk data
        │   ├── service/               # Validasi dan aturan bisnis
        │   └── util/                  # Dialog, tabel, denda, cover
        ├── main/resources/
        │   ├── db.properties.example  # Contoh pengaturan database
        │   └── com/library/
        │       ├── assets/            # Gambar dan cover buku
        │       └── view/              # FXML dan CSS
        └── test/java/com/library/     # Test otomatis
```

## Database

```mermaid
erDiagram
    roles ||--o{ users : "dimiliki"
    users ||--o{ loans : "meminjam"
    books ||--o{ loans : "dipinjam"

    roles {
        int id PK
        varchar name
    }
    users {
        int id PK
        varchar username
        varchar password_hash
        varchar full_name
        int role_id FK
    }
    books {
        int id PK
        varchar isbn
        varchar title
        varchar author
        varchar publisher
        int publish_year
        varchar category
        int stock
        text cover_path
        text description
    }
    loans {
        int id PK
        int user_id FK
        int book_id FK
        date loan_date
        date due_date
        date return_date
        varchar status
        int fine
    }
```

Diagram ini memuat kolom utama saja. Struktur lengkapnya, termasuk constraint, index, trigger, dan view, ada di
[`perpustakaan_kampus.sql`](docs/perpustakaan_kampus.sql).

## Testing

```bash
cd library
mvn test
```

Test yang butuh database dilewati secara default. Cara menjalankannya ada di
[panduan instalasi](docs/INSTALASI.md#7-menjalankan-test-opsional).

## Keterbatasan

Proyek ini dibuat untuk keperluan akademik, jadi belum siap dipakai di lingkungan nyata:

- Password user masih disimpan sebagai teks biasa, belum di-hash.
- Laporan peminjaman (PDF) dan logout otomatis yang ada di SKPL belum dibuat.
- Pembayaran denda dicatat di luar aplikasi.

## Dokumen Pendukung

- [Panduan instalasi](docs/INSTALASI.md)
- [SKPL (Spesifikasi Kebutuhan Perangkat Lunak)](<docs/SKPL SISTEM INFORMASI PERPUSTAKAAN KAMPUS.pdf>)
- [Poster](<docs/Poster Sistem Informasi Perpustakaan Kampus.png>)
- [File SQL](docs/perpustakaan_kampus.sql)

---

*"Teknologi mempermudah proses, sistem yang baik mempermudah manusia."*
