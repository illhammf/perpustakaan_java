package com.library.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import com.library.TestDb;
import com.library.config.Db;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.service.AdminService;
import com.library.service.LibraryService;
import com.library.service.LoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Data awal: user 3 (mhs001) sedang meminjam buku 1 lewat loan 1. */
@EnabledIfSystemProperty(named = TestDb.PROPERTY, matches = ".+")
class DaoIntegrationTest {
    private static final int MHS = 3;

    private final LoanDao loanDao = new LoanDao();
    private final BookDao bookDao = new BookDao();
    private final LibraryService library = new LibraryService();
    private final LoanService loans = new LoanService();
    private final AdminService admin = new AdminService();

    @BeforeEach
    void reset() throws Exception {
        TestDb.reset();
    }

    private static int stock(int bookId) throws Exception {
        return TestDb.queryInt("SELECT stock FROM books WHERE id=" + bookId);
    }

    private static void makeLate(int days) throws Exception {
        TestDb.exec("UPDATE loans SET loan_date=CURRENT_DATE-" + (days + 7) + ", due_date=CURRENT_DATE-" + days + " WHERE id=1");
    }

    @Test
    void bukuTelatYangDikembalikanBerstatusDikembalikanDenganDenda() throws Exception {
        makeLate(3);
        loanDao.returnBookTx(1);
        Loan loan = loanDao.findLoansByUser(MHS).get(0);
        assertEquals("DIKEMBALIKAN", loan.getStatus());
        assertEquals(6000, loan.getFine());
    }

    @Test
    void dataLamaYangSudahKembaliTidakTampilTerlambat() throws Exception {
        TestDb.exec("UPDATE loans SET return_date=CURRENT_DATE, status='TERLAMBAT' WHERE id=1");
        assertEquals("DIKEMBALIKAN", loanDao.findLoansByUser(MHS).get(0).getStatus());
    }

    @Test
    void bukuYangMasihDipinjamTidakBisaDipinjamLagi() throws Exception {
        int before = stock(1);
        Exception ex = assertThrows(IllegalStateException.class, () -> loanDao.borrowBookTx(MHS, 1, 7));
        assertTrue(ex.getMessage().contains("sudah"), ex.getMessage());
        assertEquals(before, stock(1));
    }

    @Test
    void bukuBisaDipinjamLagiSetelahDikembalikan() throws Exception {
        loanDao.returnBookTx(1);
        loanDao.borrowBookTx(MHS, 1, 7);
        assertEquals(2, loanDao.findLoansByUser(MHS).size());
    }

    @Test
    void editTanggalMenyesuaikanStatus() throws Exception {
        LocalDate today = LocalDate.now();
        loans.updateLoanDates(1, today.minusDays(9), today.minusDays(2));
        assertEquals("TERLAMBAT", loanDao.findActiveLoans().get(0).getStatus());
        loans.updateLoanDates(1, today, today.plusDays(7));
        Loan loan = loanDao.findActiveLoans().get(0);
        assertEquals("DIPINJAM", loan.getStatus());
        assertEquals(today.plusDays(7), loan.getDueDate());
    }

    @Test
    void jatuhTempoSebelumTanggalPinjamDitolak() {
        LocalDate today = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> loans.updateLoanDates(1, today, today.minusDays(1)));
    }

    @Test
    void transaksiYangGagalDibatalkanSemua() throws Exception {
        int before = stock(1);
        assertThrows(IllegalStateException.class, () -> Db.inTransaction(conn -> {
            conn.createStatement().executeUpdate("UPDATE books SET stock = stock + 10 WHERE id=1");
            throw new IllegalStateException("gagal di tengah jalan");
        }));
        assertEquals(before, stock(1));
    }

    @Test
    void userDenganPinjamanAktifTidakBisaDihapus() throws Exception {
        Exception ex = assertThrows(IllegalStateException.class, () -> admin.deleteUser(MHS));
        assertTrue(ex.getMessage().contains("pinjaman aktif"), ex.getMessage());
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM loans"));
    }

    @Test
    void userTanpaPinjamanBisaDihapus() throws Exception {
        admin.deleteUser(2);
        assertEquals(0, TestDb.queryInt("SELECT COUNT(*) FROM users WHERE id=2"));
    }

    @Test
    void userDenganRiwayatDitolakDenganPesanJelasJikaDatabaseMelarang() throws Exception {
        TestDb.exec("ALTER TABLE loans DROP CONSTRAINT loans_user_id_fkey; "
                + "ALTER TABLE loans ADD CONSTRAINT fk_loans_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT");
        loanDao.returnBookTx(1);
        Exception ex = assertThrows(IllegalStateException.class, () -> admin.deleteUser(MHS));
        assertTrue(ex.getMessage().contains("riwayat"), ex.getMessage());
    }

    @Test
    void detailBukuTersimpanSaatTambah() throws Exception {
        library.addBook(book("Baru", "978-1", 2020));
        Book saved = library.searchBooksByTitle("Baru").get(0);
        assertDetail(saved, "978-1", 2020);
    }

    @Test
    void detailBukuTersimpanSaatEdit() throws Exception {
        Book edited = book("Diedit", "978-2", 1999);
        edited.setId(1);
        library.updateBook(edited);
        assertDetail(bookDao.findAll().get(0), "978-2", 1999);
    }

    @Test
    void isbnKosongDisimpanNull() throws Exception {
        library.addBook(book("Tanpa ISBN", "  ", null));
        Book saved = library.searchBooksByTitle("Tanpa ISBN").get(0);
        assertNull(saved.getIsbn());
        assertNull(saved.getPublishYear());
        assertEquals(1, TestDb.queryInt("SELECT COUNT(*) FROM books WHERE isbn IS NULL"));
    }

    @Test
    void isbnDobelDitolakDenganPesanJelas() throws Exception {
        TestDb.exec("ALTER TABLE books ADD CONSTRAINT books_isbn_key UNIQUE (isbn)");
        Exception ex = assertThrows(IllegalStateException.class,
                () -> library.addBook(book("Dobel", "978-0000000001", null)));
        assertTrue(ex.getMessage().contains("ISBN"), ex.getMessage());
    }

    @Test
    void tahunTerbitDiLuarBatasDitolak() {
        assertThrows(IllegalArgumentException.class, () -> library.addBook(book("Kuno", null, 1800)));
    }

    private static Book book(String title, String isbn, Integer year) {
        Book b = new Book(0, title, "Penulis", 1, null, null);
        b.setIsbn(isbn);
        b.setPublisher("Penerbit");
        b.setPublishYear(year);
        b.setCategory("Kategori");
        return b;
    }

    private static void assertDetail(Book b, String isbn, int year) {
        assertEquals(isbn, b.getIsbn());
        assertEquals("Penerbit", b.getPublisher());
        assertEquals(year, b.getPublishYear());
        assertEquals("Kategori", b.getCategory());
    }
}
