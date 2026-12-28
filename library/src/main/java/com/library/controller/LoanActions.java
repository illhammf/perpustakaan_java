package com.library.controller;

import java.time.LocalDate;

import com.library.model.Loan;
import com.library.service.LoanService;
import com.library.util.DialogUtil;
import com.library.util.MessageLabel;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;

/** Aksi pada tabel pinjaman aktif yang sama untuk admin dan pustakawan. */
final class LoanActions {
    private final LoanService service;
    private final TableView<Loan> table;
    private final Label message;
    private final Runnable refresh;

    LoanActions(LoanService service, TableView<Loan> table, Label message, Runnable refresh) {
        this.service = service;
        this.table = table;
        this.message = message;
        this.refresh = refresh;
    }

    /** Pinjaman yang dipilih, atau null (setelah memberi tahu pengguna) kalau belum ada. */
    Loan selectedOrWarn() {
        Loan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageLabel.error(message, "Pilih data peminjaman dulu.");
            DialogUtil.showInfo("Belum dipilih", "Pilih data peminjaman di tabel terlebih dahulu.");
        }
        return selected;
    }

    void editDates() {
        Loan loan = selectedOrWarn();
        if (loan == null) return;

        DatePicker loanDate = new DatePicker(loan.getLoanDate());
        DatePicker dueDate = new DatePicker(loan.getDueDate());
        if (!showDatesDialog(loanDate, dueDate)) return;

        try {
            service.updateLoanDates(loan.getId(), loanDate.getValue(), dueDate.getValue());
            refresh.run();
            MessageLabel.ok(message, "Tanggal berhasil diperbarui (ID: " + loan.getId() + ")");
            DialogUtil.showSuccess("Berhasil", "Tanggal pinjam & jatuh tempo berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            DialogUtil.showWarning("Input salah", ex.getMessage());
        } catch (Exception ex) {
            MessageLabel.error(message, "Gagal edit tanggal: " + ex.getMessage());
            DialogUtil.showError("Gagal edit tanggal", ex);
        }
    }

    void returnBook(Loan loan) {
        try {
            service.returnBook(loan.getId());
            refresh.run();
            MessageLabel.ok(message, "Pengembalian sukses. Status & denda terupdate.");
            DialogUtil.showSuccess("Berhasil", "Buku berhasil dikembalikan.");
        } catch (Exception ex) {
            MessageLabel.error(message, "Gagal: " + ex.getMessage());
            DialogUtil.showError("Gagal pengembalian", ex);
        }
    }

    private static boolean showDatesDialog(DatePicker loanDate, DatePicker dueDate) {
        GridPane form = DialogUtil.formGrid();
        form.addRow(0, new Label("Tanggal Pinjam"), loanDate);
        form.addRow(1, new Label("Jatuh Tempo"), dueDate);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Tanggal Peminjaman");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form);
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
