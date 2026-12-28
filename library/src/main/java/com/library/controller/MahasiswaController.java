package com.library.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import com.library.Session;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.User;
import com.library.service.LibraryService;
import com.library.service.LoanService;
import com.library.util.CoverResolver;
import com.library.util.DialogUtil;
import com.library.util.TableColumns;
import com.library.util.Text;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

public class MahasiswaController {

    private static final int COVER_WIDTH = 232;
    private static final int COVER_HEIGHT = 150;

    @FXML private TextField searchField;
    @FXML private Label pageTitleLabel;
    @FXML private Label loginInfoLabel;
    @FXML private Label overdueLabel;

    // ===== KOLEKSI BUKU =====
    @FXML private ScrollPane bookScroll;
    @FXML private TilePane tileBooks;

    // ===== PINJAMAN SAYA =====
    @FXML private VBox loanPane;
    @FXML private TableView<Loan> loanTable;
    @FXML private TableColumn<Loan, Integer> colLoanId;
    @FXML private TableColumn<Loan, String> colBookTitle;
    @FXML private TableColumn<Loan, String> colLoanDate;
    @FXML private TableColumn<Loan, String> colDueDate;
    @FXML private TableColumn<Loan, String> colStatus;
    @FXML private TableColumn<Loan, Integer> colFine;
    @FXML private Button btnReturn;

    private final LibraryService libraryService = new LibraryService();
    private final LoanService loanService = new LoanService();
    private List<Book> allBooks = new ArrayList<>();

    @FXML
    public void initialize() {
        User user = Session.getCurrentUser();
        if (user != null) loginInfoLabel.setText("Login sebagai: " + user.getFullName() + " (" + user.getRoleName() + ")");

        TableColumns.loan(colLoanId, colBookTitle, colLoanDate, colDueDate, colStatus, colFine);
        btnReturn.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !isActive(loanTable.getSelectionModel().getSelectedItem()),
                loanTable.getSelectionModel().selectedItemProperty()));

        loadBooks();
        loadLoans();
        goHome(null);
    }

    private static boolean isActive(Loan loan) {
        return loan != null && loan.getReturnDate() == null;
    }

    // ==========================
    // MENU
    // ==========================
    @FXML
    public void goHome(ActionEvent e) {
        showBooks("Rekomendasi / Koleksi Buku", allBooks);
    }

    @FXML
    public void goCari(ActionEvent e) {
        showBooks("Cari & Pinjam Buku", filterBooks(keyword()));
    }

    @FXML
    public void goPinjaman(ActionEvent e) {
        showPage("Pinjaman Saya", false);
        loadLoans();
    }

    private void showBooks(String title, List<Book> books) {
        showPage(title, true);
        tileBooks.getChildren().setAll(books.stream().map(this::createBookCard).toList());
    }

    private void showPage(String title, boolean books) {
        pageTitleLabel.setText(title);
        Navigator.setShown(bookScroll, books);
        Navigator.setShown(loanPane, !books);
    }

    @FXML
    public void handleRefresh(ActionEvent e) {
        searchField.setText("");
        loadBooks();
        loadLoans();
        goHome(null);
        DialogUtil.showSuccess("Berhasil", "Data berhasil diperbarui.");
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        Navigator.logout((Node) event.getSource());
    }

    // ==========================
    // KOLEKSI BUKU
    // ==========================
    private void loadBooks() {
        try {
            allBooks = libraryService.getAllBooks();
            if (allBooks.isEmpty()) {
                DialogUtil.showInfo("Koleksi kosong", "Belum ada buku di database. Silakan hubungi pustakawan untuk menambahkan data buku.");
            }
        } catch (Exception ex) {
            DialogUtil.showError("Gagal memuat data buku", ex);
        }
    }

    @FXML
    public void handleSearchTop(ActionEvent e) {
        String keyword = keyword();
        goCari(null);

        int found = tileBooks.getChildren().size();
        if (keyword.isEmpty()) {
            DialogUtil.showInfo("Kata kunci kosong", "Kamu belum mengetik kata kunci. Menampilkan semua buku.");
        } else if (found == 0) {
            DialogUtil.showInfo("Tidak ditemukan", "Buku tidak ditemukan untuk kata kunci: " + keyword);
        } else {
            DialogUtil.showSuccess("Hasil pencarian", "Ditemukan " + found + " buku untuk kata kunci: " + keyword);
        }
    }

    private String keyword() {
        return Text.trimmed(searchField.getText()).toLowerCase();
    }

    private List<Book> filterBooks(String keyword) {
        return allBooks.stream()
                .filter(b -> Text.orEmpty(b.getTitle()).toLowerCase().contains(keyword)
                        || Text.orEmpty(b.getAuthor()).toLowerCase().contains(keyword))
                .toList();
    }

    private VBox createBookCard(Book b) {
        StackPane coverBox = new StackPane(createCover(b));
        coverBox.getStyleClass().add("book-cover");
        coverBox.setPrefSize(COVER_WIDTH, COVER_HEIGHT);
        coverBox.setMinSize(COVER_WIDTH, COVER_HEIGHT);
        coverBox.setMaxSize(COVER_WIDTH, COVER_HEIGHT);

        Label title = styledLabel(b.getTitle(), "book-title");
        title.setWrapText(true);
        Label meta = styledLabel(dashIfBlank(b.getAuthor()) + " • Stok: " + b.getStock(), "book-meta");
        meta.setWrapText(true);

        VBox card = new VBox(10, coverBox, title, meta, createBorrowButton("Pinjam", b));
        card.getStyleClass().add("book-card");
        card.setPrefWidth(260);
        card.setMinHeight(360);
        card.setOnMouseClicked(e -> showBookDetail(b));
        return card;
    }

    private Node createCover(Book b) {
        URL url = CoverResolver.resolve(b.getCoverPath(), b.getId()).orElse(null);
        Image image = url == null ? null : new Image(url.toExternalForm());
        if (image == null || image.isError()) return styledLabel("No Cover", "no-cover");

        ImageView view = new ImageView(image);
        view.setFitWidth(COVER_WIDTH);
        view.setFitHeight(COVER_HEIGHT);
        view.setPreserveRatio(false);
        return view;
    }

    private Button createBorrowButton(String text, Book b) {
        Button button = new Button(text);
        button.getStyleClass().add("btn-primary");
        button.setDisable(b.getStock() <= 0);
        button.setOnAction(e -> confirmBorrow(b));
        return button;
    }

    private static Label styledLabel(String text, String styleClass) {
        Label label = new Label(Text.orEmpty(text));
        label.getStyleClass().add(styleClass);
        return label;
    }

    private void showBookDetail(Book b) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Detail Buku");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(new ButtonType("Tutup", ButtonBar.ButtonData.CANCEL_CLOSE));

        VBox root = new VBox(12);
        root.setStyle("-fx-padding:16; -fx-background-color:white;");

        Label title = new Label(Text.orEmpty(b.getTitle()));
        title.setStyle("-fx-font-size:18px; -fx-font-weight:900; -fx-text-fill:#0f172a;");
        Label author = new Label("Penulis: " + dashIfBlank(b.getAuthor()));
        author.setStyle("-fx-text-fill:#334155; -fx-font-weight:700;");
        Label stock = new Label("Stok: " + b.getStock());
        stock.setStyle("-fx-text-fill:#64748b; -fx-font-weight:800;");

        String description = Text.trimmed(b.getDescription());
        Label descriptionLabel = new Label(description.isEmpty() ? "Deskripsi belum tersedia." : description);
        descriptionLabel.setStyle("-fx-text-fill:#334155;");
        descriptionLabel.setWrapText(true);
        root.getChildren().addAll(title, author, stock, new Separator(), new Label("Deskripsi:"), descriptionLabel);

        String extra = buildExtraInfo(b);
        if (!extra.isEmpty()) {
            Label extraLabel = new Label(extra);
            extraLabel.setStyle("-fx-text-fill:#64748b;");
            extraLabel.setWrapText(true);
            root.getChildren().addAll(new Separator(), new Label("Info tambahan:"), extraLabel);
        }

        Button borrow = createBorrowButton("Pinjam Buku", b);
        borrow.setOnAction(e -> {
            dialog.close();
            confirmBorrow(b);
        });
        root.getChildren().add(borrow);

        dialog.getDialogPane().setContent(root);
        dialog.showAndWait();
    }

    private static String buildExtraInfo(Book b) {
        List<String> lines = new ArrayList<>();
        addInfo(lines, "ISBN", b.getIsbn());
        addInfo(lines, "Publisher", b.getPublisher());
        addInfo(lines, "Kategori", b.getCategory());
        addInfo(lines, "Tahun", b.getPublishYear() == null ? null : b.getPublishYear().toString());
        return String.join("\n", lines);
    }

    private static void addInfo(List<String> lines, String name, String value) {
        if (value != null && !value.isBlank()) lines.add(name + ": " + value);
    }

    private static String dashIfBlank(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    // ==========================
    // PINJAM & KEMBALIKAN
    // ==========================
    private void confirmBorrow(Book b) {
        User user = currentUserOrLogin();
        if (user == null) return;
        if (!DialogUtil.confirm("Konfirmasi", "Pinjam buku: " + Text.orEmpty(b.getTitle()),
                "Due date otomatis (" + LoanService.LOAN_DAYS + " hari). Lanjut?")) return;

        try {
            loanService.borrowBook(user.getId(), b.getId());
            DialogUtil.showSuccess("Berhasil", "Buku berhasil dipinjam. Silakan cek menu Pinjaman Saya.");
            loadBooks();
            goPinjaman(null);
        } catch (IllegalStateException ex) {
            DialogUtil.showWarning("Tidak bisa dipinjam", ex.getMessage());
        } catch (Exception ex) {
            DialogUtil.showError("Gagal meminjam buku", ex);
        }
    }

    @FXML
    public void handleReturnSelected(ActionEvent e) {
        Loan selected = loanTable.getSelectionModel().getSelectedItem();
        if (!isActive(selected)) return; // tombolnya juga nonaktif

        if (!DialogUtil.confirm("Konfirmasi Pengembalian", "Kembalikan buku: " + Text.orEmpty(selected.getBookTitle()),
                "Jika terlambat, sistem akan menghitung denda otomatis.")) return;

        try {
            loanService.returnBook(selected.getId());
            DialogUtil.showSuccess("Berhasil", "Buku berhasil dikembalikan.");
            loadBooks();
            loadLoans();
        } catch (Exception ex) {
            DialogUtil.showError("Gagal mengembalikan buku", ex);
        }
    }

    /** User yang sedang login, atau null setelah diarahkan ke halaman login. */
    private User currentUserOrLogin() {
        User user = Session.getCurrentUser();
        if (user == null) {
            DialogUtil.showError("Session habis", "Session user tidak terbaca. Silakan login ulang.");
            Navigator.logout(tileBooks);
        }
        return user;
    }

    @FXML
    public void loadLoans() {
        User user = Session.getCurrentUser();
        if (user == null) return;
        try {
            loanTable.getItems().setAll(loanService.getLoansByUser(user.getId()));
            int overdue = loanService.countOverdue(user.getId());
            overdueLabel.setText(overdue == 0 ? "" : "⚠ Pinjaman terlambat: " + overdue + " — segera kembalikan.");
        } catch (Exception ex) {
            DialogUtil.showError("Gagal memuat data pinjaman", ex);
        }
    }
}
