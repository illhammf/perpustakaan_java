package com.library.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import com.library.model.Loan;
import org.junit.jupiter.api.Test;

class FineCalculatorTest {
    private static final LocalDate DUE = LocalDate.of(2026, 1, 10);

    private static Loan loan(LocalDate returnDate, int fine) {
        return new Loan(1, 1, 1, "Buku", DUE.minusDays(7), DUE, returnDate, "TERLAMBAT", fine);
    }

    @Test
    void tepatHariJatuhTempoTidakKenaDenda() {
        assertEquals(0, FineCalculator.calculate(DUE, DUE));
    }

    @Test
    void kembaliLebihAwalTidakKenaDenda() {
        assertEquals(0, FineCalculator.calculate(DUE, DUE.minusDays(3)));
    }

    @Test
    void dendaDuaRibuPerHariTelat() {
        assertEquals(6000, FineCalculator.calculate(DUE, DUE.plusDays(3)));
    }

    @Test
    void pinjamanAktifMemakaiDendaBerjalan() {
        assertEquals(4000, FineCalculator.fineOf(loan(null, 0), DUE.plusDays(2)));
    }

    @Test
    void pinjamanSelesaiMemakaiDendaTersimpan() {
        assertEquals(2000, FineCalculator.fineOf(loan(DUE.plusDays(1), 2000), DUE.plusDays(30)));
    }
}
