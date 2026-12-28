-- =========================================================
-- SISTEM INFORMASI PERPUSTAKAAN KAMPUS (PostgreSQL)
-- FULL SQL: DDL + RELASI + CONSTRAINT + INDEX + TRIGGER + SEED
-- =========================================================

-- =========================
-- RESET (aman untuk dev)
-- =========================
DROP TABLE IF EXISTS loans CASCADE;
DROP TABLE IF EXISTS books CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;

-- =========================
-- TABLE: roles
-- =========================
CREATE TABLE roles (
  id   SERIAL PRIMARY KEY,
  name VARCHAR(30) NOT NULL UNIQUE
);

-- =========================
-- TABLE: users
-- =========================
CREATE TABLE users (
  id            SERIAL PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,          -- dipakai sebagai password (plain)
  full_name     VARCHAR(100) NOT NULL,
  role_id       INTEGER NOT NULL REFERENCES roles(id)
                  ON UPDATE CASCADE
                  ON DELETE RESTRICT,
  created_at    TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  has_overdue   BOOLEAN DEFAULT FALSE
);

-- =========================
-- TABLE: books
-- =========================
CREATE TABLE books (
  id           SERIAL PRIMARY KEY,
  isbn         VARCHAR(30),
  title        VARCHAR(150) NOT NULL,
  author       VARCHAR(120) NOT NULL,
  publisher    VARCHAR(120),
  publish_year INTEGER,
  category     VARCHAR(80),
  stock        INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
  created_at   TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  cover_path   TEXT,
  description  TEXT
);

-- Trigger auto-update updated_at untuk books
CREATE OR REPLACE FUNCTION set_books_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = CURRENT_TIMESTAMP;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_books_updated_at
BEFORE UPDATE ON books
FOR EACH ROW
EXECUTE FUNCTION set_books_updated_at();

-- =========================
-- TABLE: loans
-- =========================
CREATE TABLE loans (
  id          SERIAL PRIMARY KEY,
  user_id     INTEGER NOT NULL REFERENCES users(id)
                ON UPDATE CASCADE
                ON DELETE CASCADE,
  book_id     INTEGER NOT NULL REFERENCES books(id)
                ON UPDATE CASCADE
                ON DELETE RESTRICT,

  loan_date   DATE NOT NULL,
  due_date    DATE NOT NULL,
  return_date DATE,

  status      VARCHAR(20) NOT NULL DEFAULT 'DIPINJAM',
  fine        INTEGER NOT NULL DEFAULT 0 CHECK (fine >= 0),

  notes       TEXT,
  created_at  TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  notified    BOOLEAN DEFAULT FALSE,

  -- validasi tanggal
  CONSTRAINT chk_due_after_loan CHECK (due_date >= loan_date),
  CONSTRAINT chk_return_after_loan CHECK (return_date IS NULL OR return_date >= loan_date)
);

-- =========================
-- INDEX (biar query cepat)
-- =========================
CREATE INDEX idx_users_role_id       ON users(role_id);
CREATE INDEX idx_books_title_lower   ON books(LOWER(title));
CREATE INDEX idx_books_author_lower  ON books(LOWER(author));
CREATE INDEX idx_loans_user_id       ON loans(user_id);
CREATE INDEX idx_loans_book_id       ON loans(book_id);
CREATE INDEX idx_loans_due_date      ON loans(due_date);
CREATE INDEX idx_loans_status        ON loans(status);

-- =========================================================
-- VIEW HITUNG TELAT & DENDA PERHARI
-- Denada real-time: telat_hari * 2000 (tanpa ubah kolom fine)
-- =========================================================
CREATE OR REPLACE VIEW v_loans_with_fine_calc AS
SELECT
  l.*,
  CASE
    WHEN l.return_date IS NULL THEN GREATEST(0, (CURRENT_DATE - l.due_date))
    ELSE GREATEST(0, (l.return_date - l.due_date))
  END AS late_days,
  CASE
    WHEN l.return_date IS NULL THEN GREATEST(0, (CURRENT_DATE - l.due_date)) * 2000
    ELSE GREATEST(0, (l.return_date - l.due_date)) * 2000
  END AS fine_calc_2000,
  CASE
    WHEN (CASE
            WHEN l.return_date IS NULL THEN GREATEST(0, (CURRENT_DATE - l.due_date))
            ELSE GREATEST(0, (l.return_date - l.due_date))
          END) > 0
    THEN 'TELAT'
    ELSE 'TIDAK'
  END AS is_late
FROM loans l;

-- =========================================================
-- SEED DATA (opsional)
-- =========================================================

-- Roles
INSERT INTO roles(name) VALUES
('ADMIN'),
('PUSTAKAWAN'),
('MAHASISWA');

-- Users (password_hash anggap password biasa sesuai UserDao)
INSERT INTO users(username, password_hash, full_name, role_id) VALUES
('admin',   'admin123',   'Administrator',      (SELECT id FROM roles WHERE name='ADMIN')),
('pustaka', 'pustaka123', 'Petugas Pustakawan', (SELECT id FROM roles WHERE name='PUSTAKAWAN')),
('mhs001',  'mhs123',     'Mahasiswa 001',      (SELECT id FROM roles WHERE name='MAHASISWA'));

-- Books contoh
INSERT INTO books(isbn, title, author, publisher, publish_year, category, stock, cover_path, description) VALUES
('978-0000000001', 'Cinta Itu Luka',    'Eka Kurniawan', 'Gramedia', 2014, 'Novel', 5, 'covers/book_1.jpeg', 'Novel populer Indonesia.'),
('978-0000000002', 'Hukum Tata Ruang',  'Anonim',        'Erlangga', 2010, 'Hukum',  3, 'covers/book_2.jpeg', 'Referensi tentang hukum tata ruang.'),
('978-0000000003', 'Komunikasi Bisnis', 'Anonim',        'Andi',     2012, 'Bisnis', 2, 'covers/book_3.jpeg', 'Materi komunikasi bisnis.');

-- Loan contoh
INSERT INTO loans(user_id, book_id, loan_date, due_date, status, fine) VALUES
(
  (SELECT id FROM users WHERE username='mhs001'),
  (SELECT id FROM books WHERE title='Cinta Itu Luka' LIMIT 1),
  CURRENT_DATE,
  CURRENT_DATE + INTERVAL '7 day',
  'DIPINJAM',
  0
);

-- =========================================================
-- SELESAI
-- =========================================================
