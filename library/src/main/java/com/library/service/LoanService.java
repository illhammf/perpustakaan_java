package com.library.service;

import java.time.LocalDate;
import java.util.List;

import com.library.dao.LoanDao;
import com.library.model.Loan;

/** Aturan peminjaman, dipakai bersama oleh admin, pustakawan, dan mahasiswa. */
public class LoanService {

    public static final int LOAN_DAYS = 7;

    private final LoanDao loanDao = new LoanDao();

    public List<Loan> getActiveLoans() throws Exception {
        loanDao.markOverdueLoans();
        return loanDao.findActiveLoans();
    }

    public List<Loan> getLoansByUser(int userId) throws Exception {
        loanDao.markOverdueLoans();
        return loanDao.findLoansByUser(userId);
    }

    public int countOverdue(int userId) throws Exception {
        return loanDao.countOverdueByUser(userId);
    }

    public void borrowBook(int userId, int bookId) throws Exception {
        loanDao.borrowBookTx(userId, bookId, LOAN_DAYS);
    }

    public void returnBook(int loanId) throws Exception {
        loanDao.returnBookTx(loanId);
    }

    public void updateLoanDates(int loanId, LocalDate loanDate, LocalDate dueDate) throws Exception {
        if (loanDate == null || dueDate == null) {
            throw new IllegalArgumentException("Tanggal pinjam dan jatuh tempo wajib diisi.");
        }
        if (dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Jatuh tempo tidak boleh sebelum tanggal pinjam.");
        }
        loanDao.updateLoanDates(loanId, loanDate, dueDate);
    }
}
