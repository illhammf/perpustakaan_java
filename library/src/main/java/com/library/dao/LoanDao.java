package com.library.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.library.config.Db;
import com.library.model.Loan;
import com.library.util.FineCalculator;

public class LoanDao {

    private static final String SELECT = """
            SELECT l.id, l.user_id, l.book_id, b.title AS book_title,
                   l.loan_date, l.due_date, l.return_date, l.fine,
                   CASE WHEN l.return_date IS NOT NULL THEN 'DIKEMBALIKAN' ELSE l.status END AS status
            FROM loans l
            JOIN books b ON b.id = l.book_id
            """;

    /** Semua pinjaman milik satu user, termasuk yang sudah dikembalikan. */
    public List<Loan> findLoansByUser(int userId) throws Exception {
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE l.user_id = ? ORDER BY l.id DESC")) {
            ps.setInt(1, userId);
            return readLoans(ps);
        }
    }

    /** Untuk pustakawan/admin: semua pinjaman yang belum kembali. */
    public List<Loan> findActiveLoans() throws Exception {
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE l.return_date IS NULL ORDER BY l.due_date ASC")) {
            return readLoans(ps);
        }
    }

    /** Tandai semua pinjaman aktif yang lewat jatuh tempo sebagai TERLAMBAT. */
    public void markOverdueLoans() throws Exception {
        String sql = """
            UPDATE loans
            SET status = 'TERLAMBAT'
            WHERE return_date IS NULL
              AND due_date < CURRENT_DATE
              AND status <> 'TERLAMBAT'
        """;
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    public int countOverdueByUser(int userId) throws Exception {
        String sql = """
            SELECT COUNT(*) AS cnt
            FROM loans
            WHERE user_id = ?
              AND return_date IS NULL
              AND due_date < CURRENT_DATE
        """;
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        }
    }

    /** Pinjam buku: catat pinjaman dan kurangi stok dalam satu transaksi. */
    public void borrowBookTx(int userId, int bookId, int daysDue) throws Exception {
        Db.inTransaction(conn -> {
            // baris buku dikunci dulu, jadi dua peminjaman bersamaan tidak bisa lolos dari cek di bawah
            int stock = getStockForUpdate(conn, bookId);
            if (hasActiveLoan(conn, userId, bookId)) {
                throw new IllegalStateException("Buku ini sudah kamu pinjam dan belum dikembalikan.");
            }
            if (stock <= 0) throw new IllegalStateException("Stok buku habis.");

            LocalDate loanDate = LocalDate.now();
            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO loans(user_id, book_id, loan_date, due_date, status, fine)
                VALUES (?, ?, ?, ?, 'DIPINJAM', 0)
            """)) {
                ps.setInt(1, userId);
                ps.setInt(2, bookId);
                ps.setDate(3, Date.valueOf(loanDate));
                ps.setDate(4, Date.valueOf(loanDate.plusDays(daysDue)));
                ps.executeUpdate();
            }
            changeStock(conn, bookId, -1);
        });
    }

    /** Kembalikan buku: simpan denda final dan tambah stok dalam satu transaksi. */
    public void returnBookTx(int loanId) throws Exception {
        Db.inTransaction(conn -> {
            LoanRow row = getLoanForUpdate(conn, loanId);
            if (row == null) throw new IllegalStateException("Data peminjaman tidak ditemukan.");
            if (row.returnDate() != null) throw new IllegalStateException("Buku ini sudah dikembalikan.");

            LocalDate today = LocalDate.now();
            try (PreparedStatement ps = conn.prepareStatement("""
                UPDATE loans
                SET return_date=?, status='DIKEMBALIKAN', fine=?
                WHERE id=?
            """)) {
                ps.setDate(1, Date.valueOf(today));
                ps.setInt(2, FineCalculator.calculate(row.dueDate(), today));
                ps.setInt(3, loanId);
                ps.executeUpdate();
            }
            changeStock(conn, row.bookId(), 1);
        });
    }

    /** Ubah tanggal pinjaman aktif. Status ikut menyesuaikan jatuh tempo yang baru. */
    public void updateLoanDates(int loanId, LocalDate loanDate, LocalDate dueDate) throws Exception {
        String sql = """
            UPDATE loans
            SET loan_date = ?,
                due_date  = ?,
                status    = CASE WHEN ? < CURRENT_DATE THEN 'TERLAMBAT' ELSE 'DIPINJAM' END
            WHERE id = ?
              AND return_date IS NULL
        """;
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(loanDate));
            ps.setDate(2, Date.valueOf(dueDate));
            ps.setDate(3, Date.valueOf(dueDate));
            ps.setInt(4, loanId);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Gagal update: data tidak ditemukan atau sudah dikembalikan.");
            }
        }
    }

    private static List<Loan> readLoans(PreparedStatement ps) throws SQLException {
        List<Loan> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("book_id"),
                        rs.getString("book_title"),
                        rs.getObject("loan_date", LocalDate.class),
                        rs.getObject("due_date", LocalDate.class),
                        rs.getObject("return_date", LocalDate.class),
                        rs.getString("status"),
                        rs.getInt("fine")
                ));
            }
        }
        return list;
    }

    private static void changeStock(Connection conn, int bookId, int change) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE books SET stock = stock + ? WHERE id = ?")) {
            ps.setInt(1, change);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    private static int getStockForUpdate(Connection conn, int bookId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT stock FROM books WHERE id=? FOR UPDATE")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("Buku tidak ditemukan.");
                return rs.getInt("stock");
            }
        }
    }

    private static boolean hasActiveLoan(Connection conn, int userId, int bookId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM loans WHERE user_id=? AND book_id=? AND return_date IS NULL")) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private record LoanRow(int bookId, LocalDate dueDate, LocalDate returnDate) {}

    private static LoanRow getLoanForUpdate(Connection conn, int loanId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT book_id, due_date, return_date FROM loans WHERE id=? FOR UPDATE")) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new LoanRow(
                        rs.getInt("book_id"),
                        rs.getObject("due_date", LocalDate.class),
                        rs.getObject("return_date", LocalDate.class)
                );
            }
        }
    }
}
