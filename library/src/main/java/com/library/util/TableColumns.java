package com.library.util;

import java.time.LocalDate;
import java.util.function.Function;

import com.library.model.Loan;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

/** Menghubungkan kolom tabel dengan data model. */
public final class TableColumns {
    private TableColumns() {}

    public static <S> void text(TableColumn<S, String> column, Function<S, String> getter) {
        column.setCellValueFactory(c -> new SimpleStringProperty(Text.orEmpty(getter.apply(c.getValue()))));
    }

    public static <S> void number(TableColumn<S, Integer> column, Function<S, Integer> getter) {
        column.setCellValueFactory(c -> new SimpleObjectProperty<>(getter.apply(c.getValue())));
    }

    /** Kolom pinjaman yang sama di dashboard admin, pustakawan, dan mahasiswa. */
    public static void loan(TableColumn<Loan, Integer> id, TableColumn<Loan, String> book,
                            TableColumn<Loan, String> loanDate, TableColumn<Loan, String> dueDate,
                            TableColumn<Loan, String> status, TableColumn<Loan, Integer> fine) {
        number(id, Loan::getId);
        text(book, Loan::getBookTitle);
        text(loanDate, l -> date(l.getLoanDate()));
        text(dueDate, l -> date(l.getDueDate()));
        text(status, Loan::getStatus);
        number(fine, l -> FineCalculator.fineOf(l, LocalDate.now()));
    }

    private static String date(LocalDate date) {
        return date == null ? "-" : date.toString();
    }
}
