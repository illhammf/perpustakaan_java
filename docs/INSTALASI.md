# Panduan Instalasi

Panduan ini untuk menjalankan aplikasi dari nol. Contoh perintahnya bisa dipakai di PowerShell maupun terminal lain.

## 1. Yang harus disiapkan

| Kebutuhan | Versi | Cek di terminal | Unduh |
|---|---|---|---|
| Git | bebas | `git --version` | https://git-scm.com/downloads |
| JDK | 17 atau lebih baru | `java -version` | https://adoptium.net |
| Maven | 3.9 | `mvn -version` | https://maven.apache.org/download.cgi |
| PostgreSQL | dites di 17 | `psql --version` | https://www.postgresql.org/download |
| VS Code (opsional) | bebas | - | https://code.visualstudio.com |

- JavaFX **tidak perlu** diunduh sendiri, Maven yang mengambilnya. Karena itu butuh internet saat pertama kali dijalankan.
- Kalau memakai VS Code, pasang ekstensi **Extension Pack for Java**.
- Catat password user `postgres` yang dibuat saat memasang PostgreSQL.
- Kalau `mvn` atau `psql` tidak dikenali, tambahkan folder `bin`-nya ke PATH
  (contoh: `C:\Program Files\PostgreSQL\17\bin`), lalu buka ulang terminal.

## 2. Clone project

```bash
git clone -b tambah_logika_loan https://github.com/illhammf/perpustakaan_java.git
cd perpustakaan_java
```

`-b tambah_logika_loan` diperlukan karena versi terbaru ada di branch itu.

## 3. Siapkan database

> **Perhatian:** file SQL ini menghapus tabel `loans`, `books`, `users`, dan `roles` yang sudah ada,
> lalu membuatnya ulang. Jangan jalankan di database yang datanya masih dipakai.

**Lewat terminal** (dari folder `perpustakaan_java`):

```bash
psql -U postgres -c "CREATE DATABASE perpustakaan_kampus"
psql -U postgres -d perpustakaan_kampus -f docs/perpustakaan_kampus.sql
```

**Atau lewat pgAdmin:**

1. Klik kanan **Databases** > **Create** > **Database**, beri nama `perpustakaan_kampus`.
2. Klik kanan database itu > **Query Tool**.
3. Buka file `docs/perpustakaan_kampus.sql`, lalu klik **Execute**.

## 4. Atur koneksi database

Salin file contohnya (dari folder `perpustakaan_java`):

```bash
cp library/src/main/resources/db.properties.example library/src/main/resources/db.properties
```

Buka `db.properties` yang baru, lalu sesuaikan dengan PostgreSQL kamu:

```properties
db.url=jdbc:postgresql://localhost:5432/perpustakaan_kampus
db.user=postgres
db.password=password_kamu
```

`db.properties` sudah masuk `.gitignore`, jadi password kamu tidak ikut ter-push.
Kalau password mengandung `\`, tulis dua kali (`\\`).

## 5. Jalankan aplikasi

**Lewat terminal:**

```bash
cd library
mvn javafx:run
```

**Lewat VS Code:** buka folder project, tunggu proses import Java selesai, buka
`library/src/main/java/com/library/App.java`, lalu klik **Run**.

## 6. Login

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin` |
| Pustakawan | `pustaka` | `pustaka` |
| Mahasiswa | `mhs001` | `mhs001` |

## 7. Menjalankan test (opsional)

Dari folder `library`:

```bash
mvn test
```

Test yang butuh database dilewati secara default. Untuk ikut menjalankannya, buat database khusus yang
namanya berakhiran `_test`. Isinya **dihapus** setiap test, jadi jangan pakai database utama.

```bash
psql -U postgres -c "CREATE DATABASE perpustakaan_test"
mvn test "-Dtest.db.url=jdbc:postgresql://localhost:5432/perpustakaan_test"
```

## Kalau ada masalah

| Gejala | Penyebab dan solusi |
|---|---|
| `JavaFX runtime components are missing` | Yang dijalankan bukan `App.java`. Jalankan `App.java`, jangan `LibraryApp.java`. |
| Muncul "Terjadi kesalahan saat login" | Biasanya koneksi database gagal. Pastikan PostgreSQL menyala dan isi `db.properties` benar. Detail error ada di terminal. |
| `password authentication failed` | `db.user` atau `db.password` di `db.properties` salah. |
| `Pengaturan db.url belum ada` | File `db.properties` belum dibuat, ulangi langkah 4. |
| `database "perpustakaan_kampus" does not exist` | Database belum dibuat, ulangi langkah 3. |
| `relation "users" does not exist` | File SQL belum di-import, ulangi langkah 3. |
| "Username atau password salah" | Akun tidak ada di tabel `users`. Cek isinya lewat pgAdmin. |
| `release version 17 not supported` | JDK terlalu lama, pasang JDK 17 atau lebih baru. |
