package com.library.controller;

import java.io.File;
import java.time.LocalDate;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.service.LibraryService;
import com.library.service.LoanService;
import com.library.util.DialogUtil;
import com.library.util.FineCalculator;
import com.library.util.MessageLabel;
import com.library.util.TableColumns;
import com.library.util.Text;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class PustakawanController {

    private static final String ACTIVE_MENU = "sidebar-btn-active";

    private final LibraryService service = new LibraryService();
    private final LoanService loanService = new LoanService();
    private LoanActions loanActions;

    // ===== MENU & HALAMAN =====
    @FXML private Label pageTitleLabel;
    @FXML private Button btnMenuCrud;
    @FXML private Button btnMenuReturn;
    @FXML private VBox crudPane;
    @FXML private VBox returnPane;

    // ===== BUKU =====
    @FXML private TextField searchBookField;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Integer> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, String> colAuthor;
    @FXML private TableColumn<Book, Integer> colStock;
    @FXML private Label bookMsgLabel;

    // ===== PENGEMBALIAN =====
    @FXML private TableView<Loan> loanTable;
    @FXML private TableColumn<Loan, Integer> colLoanId;
    @FXML private TableColumn<Loan, String> colLoanBook;
    @FXML private TableColumn<Loan, String> colLoanDate;
    @FXML private TableColumn<Loan, String> colDueDate;
    @FXML private TableColumn<Loan, String> colStatus;
    @FXML private TableColumn<Loan, Integer> colFine;
    @FXML private TableColumn<Loan, String> colNote;
    @FXML private Label loanMsgLabel;

    @FXML
    public void initialize() {
        TableColumns.number(colId, Book::getId);
        TableColumns.text(colTitle, Book::getTitle);
        TableColumns.text(colAuthor, Book::getAuthor);
        TableColumns.number(colStock, Book::getStock);

        TableColumns.loan(colLoanId, colLoanBook, colLoanDate, colDueDate, colStatus, colFine);
        TableColumns.text(colNote, PustakawanController::buildNote);
        loanActions = new LoanActions(loanService, loanTable, loanMsgLabel, this::refreshTables);

        goCrud(null);
        refreshTables();
    }

    // ==========================
    // MENU
    // ==========================
    @FXML
    public void goCrud(ActionEvent e) {
        showPage("Manajemen Buku", true);
    }

    @FXML
    public void goReturn(ActionEvent e) {
        showPage("Pengembalian Buku", false);
    }

    private void showPage(String title, boolean crud) {
        pageTitleLabel.setText(title);
        Navigator.setShown(crudPane, crud);
        Navigator.setShown(returnPane, !crud);
        btnMenuCrud.getStyleClass().remove(ACTIVE_MENU);
        btnMenuReturn.getStyleClass().remove(ACTIVE_MENU);
        (crud ? btnMenuCrud : btnMenuReturn).getStyleClass().add(ACTIVE_MENU);
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        Navigator.logout((Node) event.getSource());
    }

    // ==========================
    // MUAT DATA
    // ==========================
    @FXML
    public void handleRefresh() {
        MessageLabel.clear(bookMsgLabel);
        MessageLabel.clear(loanMsgLabel);
        searchBookField.setText("");
        refreshTables();
        DialogUtil.showSuccess("Berhasil", "Data pustakawan berhasil diperbarui.");
    }

    private void refreshTables() {
        refreshBooks(null);
        try {
            loanTable.getItems().setAll(loanService.getActiveLoans());
        } catch (Exception ex) {
            DialogUtil.showError("Gagal load data peminjaman", ex);
        }
    }

    private void refreshBooks(String keyword) {
        try {
            bookTable.getItems().setAll(service.searchBooksByTitle(keyword));
        } catch (Exception ex) {
            DialogUtil.showError("Gagal load data buku", ex);
        }
    }

    // ==========================
    // BUKU
    // ==========================
    @FXML
    public void handleSearchBook() {
        String keyword = Text.trimmed(searchBookField.getText());
        refreshBooks(keyword);

        if (keyword.isEmpty()) {
            MessageLabel.ok(bookMsgLabel, "Menampilkan semua buku.");
            DialogUtil.showInfo("Kata kunci kosong", "Menampilkan semua buku karena kata kunci belum diisi.");
        } else if (bookTable.getItems().isEmpty()) {
            MessageLabel.error(bookMsgLabel, "Tidak ada buku untuk kata kunci: " + keyword);
            DialogUtil.showInfo("Tidak ditemukan", "Tidak ada buku yang cocok dengan: " + keyword);
        } else {
            MessageLabel.ok(bookMsgLabel, "Ditemukan " + bookTable.getItems().size() + " buku untuk: " + keyword);
        }
    }

    @FXML
    public void handleAddBook() {
        saveBook(null);
    }

    @FXML
    public void handleEditBook() {
        Book selected = selectedBookOrWarn();
        if (selected != null) saveBook(selected);
    }

    /** Tambah buku baru kalau {@code existing} null, selain itu edit. */
    private void saveBook(Book existing) {
        String action = existing == null ? "tambah" : "edit";
        Book book = showBookDialog(existing);
        if (book == null) return;

        try {
            if (existing == null) service.addBook(book);
            else service.updateBook(book);
            MessageLabel.ok(bookMsgLabel, "Berhasil " + action + " buku.");
            DialogUtil.showSuccess("Sukses", "Berhasil " + action + " buku.");
            refreshBooks(null);
        } catch (IllegalArgumentException ex) {
            MessageLabel.error(bookMsgLabel, ex.getMessage());
            DialogUtil.showWarning("Input salah", ex.getMessage());
        } catch (Exception ex) {
            MessageLabel.error(bookMsgLabel, "Gagal " + action + ": " + ex.getMessage());
            DialogUtil.showError("Gagal " + action + " buku", ex);
        }
    }

    @FXML
    public void handleDeleteBook() {
        Book selected = selectedBookOrWarn();
        if (selected == null) return;
        if (!DialogUtil.confirm("Konfirmasi", "Hapus buku?", "Judul: " + selected.getTitle())) return;

        try {
            service.deleteBook(selected.getId());
            MessageLabel.ok(bookMsgLabel, "Berhasil hapus buku.");
            DialogUtil.showSuccess("Sukses", "Buku berhasil dihapus.");
            refreshBooks(null);
        } catch (Exception ex) {
            MessageLabel.error(bookMsgLabel, "Gagal hapus: " + ex.getMessage());
            DialogUtil.showError("Gagal hapus buku", ex);
        }
    }

    private Book selectedBookOrWarn() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageLabel.error(bookMsgLabel, "Pilih buku dulu.");
            DialogUtil.showInfo("Belum dipilih", "Pilih buku di tabel terlebih dahulu.");
        }
        return selected;
    }

    private Book showBookDialog(Book existing) {
        boolean isNew = existing == null;
        Book initial = isNew ? new Book() : existing;

        TextField title = new TextField(Text.orEmpty(initial.getTitle()));
        TextField author = new TextField(Text.orEmpty(initial.getAuthor()));
        TextField stock = new TextField(String.valueOf(initial.getStock()));
        TextField isbn = new TextField(Text.orEmpty(initial.getIsbn()));
        TextField publisher = new TextField(Text.orEmpty(initial.getPublisher()));
        TextField year = new TextField(initial.getPublishYear() == null ? "" : initial.getPublishYear().toString());
        TextField category = new TextField(Text.orEmpty(initial.getCategory()));
        TextField coverPath = new TextField(Text.orEmpty(initial.getCoverPath()));
        TextArea description = new TextArea(Text.orEmpty(initial.getDescription()));
        description.setPrefRowCount(4);

        ButtonType saveBtn = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Tambah Buku" : "Edit Buku");
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        Button chooseCover = new Button("Pilih...");
        chooseCover.setOnAction(e -> chooseCover(dialog, coverPath));
        HBox coverBox = new HBox(8, coverPath, chooseCover);
        HBox.setHgrow(coverPath, Priority.ALWAYS);

        GridPane form = DialogUtil.formGrid();
        form.addRow(0, new Label("Judul*"), title);
        form.addRow(1, new Label("Penulis*"), author);
        form.addRow(2, new Label("Stok*"), stock);
        form.addRow(3, new Label("ISBN"), isbn);
        form.addRow(4, new Label("Penerbit"), publisher);
        form.addRow(5, new Label("Tahun Terbit"), year);
        form.addRow(6, new Label("Kategori"), category);
        form.addRow(7, new Label("Cover"), coverBox);
        form.addRow(8, new Label("Deskripsi"), description);
        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            try {
                Book b = new Book();
                b.setId(initial.getId());
                b.setTitle(Text.trimmed(title.getText()));
                b.setAuthor(Text.trimmed(author.getText()));
                b.setStock(parseNumber(stock, "Stok"));
                b.setIsbn(isbn.getText());
                b.setPublisher(publisher.getText());
                b.setPublishYear(Text.trimmed(year.getText()).isEmpty() ? null : parseNumber(year, "Tahun terbit"));
                b.setCategory(category.getText());
                b.setCoverPath(coverPath.getText());
                b.setDescription(Text.trimmed(description.getText()));
                return b;
            } catch (IllegalArgumentException ex) {
                DialogUtil.showWarning("Input salah", ex.getMessage());
                return null;
            }
        });
        return dialog.showAndWait().orElse(null);
    }

    private static int parseNumber(TextField field, String name) {
        try {
            return Integer.parseInt(Text.trimmed(field.getText()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " harus berupa angka.");
        }
    }

    private static void chooseCover(Dialog<?> dialog, TextField coverPath) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih gambar cover");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar", "*.jpg", "*.jpeg", "*.png"));
        File file = chooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
        if (file != null) coverPath.setText(file.getAbsolutePath());
    }

    // ==========================
    // PENGEMBALIAN
    // ==========================
    @FXML
    public void handleEditLoanDates() {
        loanActions.editDates();
    }

    @FXML
    public void handleReturnSelected() {
        Loan loan = loanActions.selectedOrWarn();
        if (loan != null) loanActions.returnBook(loan);
    }

    private static String buildNote(Loan loan) {
        LocalDate today = LocalDate.now();
        long lateDays = FineCalculator.lateDays(loan.getDueDate(), today);
        if (lateDays == 0) return "Aman (belum jatuh tempo)";
        return "Telat " + lateDays + " hari • Estimasi denda: " + FineCalculator.fineOf(loan, today);
    }
}
