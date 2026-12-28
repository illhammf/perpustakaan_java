package com.library.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.library.model.Loan;

/** Satu-satunya tempat aturan denda, dipakai semua role. */
public final class FineCalculator {
    public static final int FINE_PER_DAY = 2000;

    private FineCalculator() {}

    public static long lateDays(LocalDate dueDate, LocalDate until) {
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, until));
    }

    public static int calculate(LocalDate dueDate, LocalDate until) {
        return Math.toIntExact(lateDays(dueDate, until) * FINE_PER_DAY);
    }

    /** Denda final kalau sudah dikembalikan, atau denda berjalan sampai {@code today} kalau belum. */
    public static int fineOf(Loan loan, LocalDate today) {
        if (loan.getReturnDate() != null) return loan.getFine();
        return loan.getDueDate() == null ? 0 : calculate(loan.getDueDate(), today);
    }
}
