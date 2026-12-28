package com.library.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.library.config.Db;
import com.library.model.Loan;
import com.library.util.FineCalculator;

public class LoanDao {

    public List<Loan> findLoansByUser(int userId) throws Exception {
        String sql = """
            SELECT l.id, l.user_id, l.book_id, b.title AS book_title,
                   l.loan_date, l.due_date, l.return_date, l.fine,
                   CASE WHEN l.return_date IS NOT NULL THEN 'DIKEMBALIKAN' ELSE l.status END AS status
            FROM loans l
            JOIN books b ON b.id = l.book_id
            WHERE l.user_id = ?
            ORDER BY l.id DESC
        """;

        List<Loan> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Loan(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("book_id"),
                            rs.getString("book_title"),
                            rs.getDate("loan_date") == null ? null : rs.getDate("loan_date").toLocalDate(),
                            rs.getDate("due_date") == null ? null : rs.getDate("due_date").toLocalDate(),
                            rs.getDate("return_date") == null ? null : rs.getDate("return_date").toLocalDate(),
                            rs.getString("status"),
                            rs.getInt("fine")
                    ));
                }
            }
        }
        return list;
    }

    /** Mark semua pinjaman aktif yang lewat due_date jadi TERLAMBAT */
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

    /** Count pinjaman terlambat user */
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

    /** Untuk pustakawan/admin: lihat semua yang belum kembali */
    public List<Loan> findActiveLoans() throws Exception {
        String sql = """
            SELECT l.id, l.user_id, l.book_id, b.title AS book_title,
                   l.loan_date, l.due_date, l.return_date, l.status, l.fine
            FROM loans l
            JOIN books b ON b.id = l.book_id
            WHERE l.return_date IS NULL
            ORDER BY l.due_date ASC
        """;

        List<Loan> list = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("book_id"),
                        rs.getString("book_title"),
                        rs.getDate("loan_date") == null ? null : rs.getDate("loan_date").toLocalDate(),
                        rs.getDate("due_date") == null ? null : rs.getDate("due_date").toLocalDate(),
                        null,
                        rs.getString("status"),
                        rs.getInt("fine")
                ));
            }
        }
        return list;
    }

    /** TRANSAKSI: Pinjam */
    public void borrowBookTx(int userId, int bookId, int daysDue) throws Exception {
        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int stock = getStockForUpdate(conn, bookId);
                // baris buku sudah dikunci, jadi dua peminjaman bersamaan tidak bisa lolos dari cek ini
                if (hasActiveLoan(conn, userId, bookId)) {
                    throw new IllegalStateException("Buku ini sudah kamu pinjam dan belum dikembalikan.");
                }
                if (stock <= 0) throw new IllegalStateException("Stok buku habis.");

                LocalDate loanDate = LocalDate.now();
                LocalDate dueDate = loanDate.plusDays(daysDue);

                try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO loans(user_id, book_id, loan_date, due_date, status, fine)
                    VALUES (?, ?, ?, ?, 'DIPINJAM', 0)
                """)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, bookId);
                    ps.setDate(3, Date.valueOf(loanDate));
                    ps.setDate(4, Date.valueOf(dueDate));
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE books SET stock = stock - 1 WHERE id = ?
                """)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** TRANSAKSI: Kembali */
    public void returnBookTx(int loanId) throws Exception {
        try (Connection conn = Db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                LoanRow row = getLoanForUpdate(conn, loanId);
                if (row == null) throw new IllegalStateException("Data peminjaman tidak ditemukan.");
                if (row.returnDate != null) throw new IllegalStateException("Buku ini sudah dikembalikan.");

                LocalDate today = LocalDate.now();
                int fine = FineCalculator.calculate(row.dueDate, today);

                try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE loans
                    SET return_date=?, status='DIKEMBALIKAN', fine=?
                    WHERE id=?
                """)) {
                    ps.setDate(1, Date.valueOf(today));
                    ps.setInt(2, fine);
                    ps.setInt(3, loanId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("""
                    UPDATE books SET stock = stock + 1 WHERE id=?
                """)) {
                    ps.setInt(1, row.bookId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int getStockForUpdate(Connection conn, int bookId) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("SELECT stock FROM books WHERE id=? FOR UPDATE")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("Buku tidak ditemukan.");
                return rs.getInt("stock");
            }
        }
    }

    private boolean hasActiveLoan(Connection conn, int userId, int bookId) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM loans WHERE user_id=? AND book_id=? AND return_date IS NULL")) {
            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static class LoanRow {
        int bookId;
        LocalDate dueDate;
        LocalDate returnDate;
        LoanRow(int bookId, LocalDate dueDate, LocalDate returnDate) {
            this.bookId = bookId;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
        }
    }

    private LoanRow getLoanForUpdate(Connection conn, int loanId) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("""
            SELECT book_id, due_date, return_date
            FROM loans
            WHERE id=? FOR UPDATE
        """)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new LoanRow(
                        rs.getInt("book_id"),
                        rs.getDate("due_date").toLocalDate(),
                        rs.getDate("return_date") == null ? null : rs.getDate("return_date").toLocalDate()
                );
            }
        }
    }

    // ==========================
    // ✅ UPDATE TANGGAL (KE DATABASE + STATUS AUTO + RESET FINE AKTIF)
    // ==========================
    public void updateLoanDates(int loanId, LocalDate loanDate, LocalDate dueDate) throws Exception {
        if (loanId <= 0) throw new IllegalArgumentException("Loan ID tidak valid.");
        if (loanDate == null || dueDate == null) throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        if (dueDate.isBefore(loanDate)) throw new IllegalArgumentException("Jatuh tempo tidak boleh sebelum tanggal pinjam.");

        // status otomatis mengikuti due_date vs hari ini
        String sql = """
            UPDATE loans
            SET loan_date = ?,
                due_date  = ?,
                status = CASE
                    WHEN return_date IS NOT NULL THEN status
                    WHEN ? < CURRENT_DATE THEN 'TERLAMBAT'
                    ELSE 'DIPINJAM'
                END,
                fine = CASE
                    WHEN return_date IS NOT NULL THEN fine
                    ELSE 0
                END
            WHERE id = ?
              AND return_date IS NULL
        """;

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(loanDate));
            ps.setDate(2, Date.valueOf(dueDate));
            ps.setDate(3, Date.valueOf(dueDate)); // untuk CASE (bandingkan ke CURRENT_DATE)
            ps.setInt(4, loanId);

            int updated = ps.executeUpdate();
            if (updated <= 0) {
                throw new IllegalStateException("Gagal update: data tidak ditemukan atau sudah dikembalikan.");
            }
        }
    }
}
