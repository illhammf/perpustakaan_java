package com.library.controller;

import java.util.List;

import com.library.Session;
import com.library.model.Loan;
import com.library.model.Role;
import com.library.model.User;
import com.library.service.AdminService;
import com.library.service.LoanService;
import com.library.util.DialogUtil;
import com.library.util.MessageLabel;
import com.library.util.TableColumns;
import com.library.util.Text;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class AdminController {

    private final AdminService service = new AdminService();
    private final LoanService loanService = new LoanService();
    private LoanActions loanActions;

    // ===== USER =====
    @FXML private TextField searchField;
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colRole;
    @FXML private Label msgLabel;
    @FXML private Label loginInfoLabel;

    // ===== PEMINJAMAN =====
    @FXML private TableView<Loan> loanTable;
    @FXML private TableColumn<Loan, Integer> colLoanId;
    @FXML private TableColumn<Loan, Integer> colLoanUser;
    @FXML private TableColumn<Loan, String> colLoanBook;
    @FXML private TableColumn<Loan, String> colLoanDate;
    @FXML private TableColumn<Loan, String> colDueDate;
    @FXML private TableColumn<Loan, String> colStatus;
    @FXML private TableColumn<Loan, Integer> colFine;
    @FXML private Label loanMsgLabel;

    @FXML
    public void initialize() {
        User current = Session.getCurrentUser();
        if (current != null) loginInfoLabel.setText("Login sebagai: " + Text.orEmpty(current.getFullName()) + " (Admin)");

        TableColumns.number(colId, User::getId);
        TableColumns.text(colUsername, User::getUsername);
        TableColumns.text(colFullName, User::getFullName);
        TableColumns.text(colRole, User::getRoleName);

        TableColumns.loan(colLoanId, colLoanBook, colLoanDate, colDueDate, colStatus, colFine);
        TableColumns.number(colLoanUser, Loan::getUserId);
        loanActions = new LoanActions(loanService, loanTable, loanMsgLabel, this::handleRefreshLoans);

        refreshUsers(null, false);
        handleRefreshLoans();
        MessageLabel.clear(loanMsgLabel);
    }

    // ==========================
    // USER
    // ==========================
    @FXML
    public void handleRefresh() {
        refreshUsers(null, true);
        handleRefreshLoans();
    }

    @FXML
    public void handleSearch() {
        String keyword = Text.trimmed(searchField.getText());
        refreshUsers(keyword.isEmpty() ? null : keyword, true);
    }

    private void refreshUsers(String keyword, boolean showMessage) {
        try {
            List<User> users = service.getUsers(keyword);
            userTable.getItems().setAll(users);

            if (!showMessage) return;
            if (keyword == null) MessageLabel.ok(msgLabel, "Data user diperbarui.");
            else if (users.isEmpty()) MessageLabel.error(msgLabel, "Tidak ada user untuk: " + keyword);
            else MessageLabel.ok(msgLabel, "Ditemukan " + users.size() + " user untuk: " + keyword);
        } catch (Exception ex) {
            MessageLabel.error(msgLabel, "Gagal load user: " + ex.getMessage());
            DialogUtil.showError("Gagal load user", ex);
        }
    }

    @FXML
    public void handleAdd() {
        saveUser(null);
    }

    @FXML
    public void handleEdit() {
        User selected = selectedUserOrWarn();
        if (selected != null) saveUser(selected);
    }

    /** Tambah user baru kalau {@code existing} null, selain itu edit. */
    private void saveUser(User existing) {
        String action = existing == null ? "tambah" : "edit";
        MessageLabel.clear(msgLabel);
        try {
            User user = showUserDialog(existing);
            if (user == null) return;

            if (existing == null) service.addUser(user);
            else service.updateUser(user);

            MessageLabel.ok(msgLabel, "Berhasil " + action + " user.");
            DialogUtil.showSuccess("Sukses", "Berhasil " + action + " user.");
            refreshUsers(null, false);
        } catch (IllegalArgumentException ex) {
            MessageLabel.error(msgLabel, ex.getMessage());
            DialogUtil.showWarning("Input kurang", ex.getMessage());
        } catch (Exception ex) {
            MessageLabel.error(msgLabel, "Gagal " + action + ": " + ex.getMessage());
            DialogUtil.showError("Gagal " + action + " user", ex);
        }
    }

    @FXML
    public void handleDelete() {
        User selected = selectedUserOrWarn();
        if (selected == null) return;

        User current = Session.getCurrentUser();
        if (current != null && current.getId() == selected.getId()) {
            MessageLabel.error(msgLabel, "Tidak bisa menghapus akun yang sedang login.");
            DialogUtil.showWarning("Aksi ditolak", "Tidak bisa menghapus akun yang sedang login.");
            return;
        }
        if (!DialogUtil.confirm("Konfirmasi", "Hapus user?", "Username: " + selected.getUsername())) return;

        try {
            service.deleteUser(selected.getId());
            MessageLabel.ok(msgLabel, "Berhasil hapus user.");
            DialogUtil.showSuccess("Sukses", "User berhasil dihapus.");
            refreshUsers(null, false);
        } catch (Exception ex) {
            MessageLabel.error(msgLabel, "Gagal hapus: " + ex.getMessage());
            DialogUtil.showError("Gagal hapus user", ex);
        }
    }

    private User selectedUserOrWarn() {
        User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageLabel.error(msgLabel, "Pilih user dulu.");
            DialogUtil.showInfo("Belum dipilih", "Pilih user di tabel terlebih dahulu.");
        }
        return selected;
    }

    private User showUserDialog(User existing) throws Exception {
        boolean isNew = existing == null;
        TextField username = new TextField(isNew ? "" : Text.orEmpty(existing.getUsername()));
        PasswordField password = new PasswordField();
        password.setPromptText(isNew ? "Wajib diisi" : "Kosongkan jika tidak ganti");
        TextField fullName = new TextField(isNew ? "" : Text.orEmpty(existing.getFullName()));

        ComboBox<Role> roleBox = new ComboBox<>();
        roleBox.setPromptText("Pilih role");
        roleBox.getItems().setAll(service.getRoles());
        if (!isNew) {
            roleBox.getItems().stream()
                    .filter(r -> r.getId() == existing.getRoleId())
                    .findFirst()
                    .ifPresent(roleBox.getSelectionModel()::select);
        }

        GridPane form = DialogUtil.formGrid();
        form.addRow(0, new Label("Username*"), username);
        form.addRow(1, new Label(isNew ? "Password*" : "Password (opsional)"), password);
        form.addRow(2, new Label("Nama lengkap*"), fullName);
        form.addRow(3, new Label("Role*"), roleBox);

        ButtonType saveBtn = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Tambah User" : "Edit User");
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().lookupButton(saveBtn).disableProperty()
                .bind(roleBox.getSelectionModel().selectedItemProperty().isNull());

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            User u = new User();
            if (!isNew) u.setId(existing.getId());
            u.setUsername(Text.trimmed(username.getText()));
            u.setPasswordHash(Text.orEmpty(password.getText())); // boleh kosong saat edit
            u.setFullName(Text.trimmed(fullName.getText()));
            u.setRoleId(roleBox.getValue().getId());
            u.setRoleName(roleBox.getValue().getName());
            return u;
        });
        return dialog.showAndWait().orElse(null);
    }

    // ==========================
    // PEMINJAMAN
    // ==========================
    @FXML
    public void handleRefreshLoans() {
        try {
            List<Loan> loans = loanService.getActiveLoans();
            loanTable.getItems().setAll(loans);
            MessageLabel.ok(loanMsgLabel, loans.isEmpty()
                    ? "Tidak ada peminjaman aktif."
                    : "Memuat " + loans.size() + " peminjaman aktif.");
        } catch (Exception ex) {
            MessageLabel.error(loanMsgLabel, "Gagal load loans: " + ex.getMessage());
            DialogUtil.showError("Gagal load peminjaman", ex);
        }
    }

    @FXML
    public void handleEditLoanDates() {
        loanActions.editDates();
    }

    @FXML
    public void handleReturnSelected() {
        Loan loan = loanActions.selectedOrWarn();
        if (loan == null) return;
        if (DialogUtil.confirm("Konfirmasi Pengembalian", "Kembalikan buku?",
                "Loan ID: " + loan.getId() + " | Buku: " + Text.orEmpty(loan.getBookTitle()))) {
            loanActions.returnBook(loan);
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        Navigator.logout((Node) event.getSource());
    }
}
