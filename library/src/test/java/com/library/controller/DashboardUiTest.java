package com.library.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import com.library.Session;
import com.library.TestDb;
import com.library.model.Loan;
import com.library.service.AuthService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@EnabledIfSystemProperty(named = TestDb.PROPERTY, matches = ".+")
class DashboardUiTest {

    @BeforeAll
    static void startFx() {
        Platform.startup(() -> { });
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void setUp() throws Exception {
        TestDb.reset();
        TestDb.exec("UPDATE loans SET loan_date=CURRENT_DATE-10, due_date=CURRENT_DATE-3");
        Session.setCurrentUser(new AuthService().login("mhs001", "mhs123"));
    }

    @AfterEach
    void tearDown() {
        Session.clear();
    }

    @Test
    void mahasiswaMelihatDendaBerjalan() throws Exception {
        assertEquals(6000, onFx(() -> fineShown("Mahasiswa")));
    }

    @Test
    void adminMelihatDendaBerjalan() throws Exception {
        assertEquals(6000, onFx(() -> fineShown("Admin")));
    }

    @Test
    void pustakawanMelihatDendaBerjalan() throws Exception {
        assertEquals(6000, onFx(() -> fineShown("Pustakawan")));
    }

    @ParameterizedTest
    @CsvSource({"admin, admin123, Dashboard Admin", "pustaka, pustaka123, Dashboard Pustakawan", "mhs001, mhs123, Dashboard Mahasiswa"})
    void akunContohMasukKeDashboardSesuaiRole(String username, String password, String title) throws Exception {
        String shown = onFx(() -> {
            FXMLLoader loader = loader("Login");
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            TextField usernameField = (TextField) loader.getNamespace().get("usernameField");
            usernameField.setText(username);
            ((TextField) loader.getNamespace().get("passwordField")).setText(password);

            loader.<LoginController>getController().handleLogin(new ActionEvent(usernameField, null));

            Labeled titleLabel = (Labeled) stage.getScene().getRoot().lookup(".topbar-title");
            return titleLabel == null ? "tetap di login" : titleLabel.getText();
        });
        assertEquals(title, shown);
    }

    /** Scene harus tetap sama, karena app.css menempel di scene. */
    @ParameterizedTest
    @ValueSource(strings = {"Admin", "Pustakawan", "Mahasiswa"})
    void logoutKembaliKeLoginDiSceneYangSama(String view) throws Exception {
        onFx(() -> {
            Scene scene = new Scene(loader(view).load());
            Stage stage = new Stage();
            stage.setScene(scene);

            ((Button) scene.getRoot().lookup(".btn-danger")).fire();

            assertSame(scene, stage.getScene());
            assertNotNull(scene.getRoot().lookup(".login-card"));
            assertNull(Session.getCurrentUser());
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    private static Integer fineShown(String view) throws Exception {
        FXMLLoader loader = loader(view);
        loader.<Parent>load();
        TableView<Loan> table = (TableView<Loan>) loader.getNamespace().get("loanTable");
        TableColumn<Loan, Integer> fine = (TableColumn<Loan, Integer>) loader.getNamespace().get("colFine");
        return fine.getCellData(table.getItems().get(0));
    }

    private static FXMLLoader loader(String view) {
        return new FXMLLoader(DashboardUiTest.class.getResource("/com/library/view/" + view + ".fxml"));
    }

    private static <T> T onFx(Callable<T> work) throws Exception {
        FutureTask<T> task = new FutureTask<>(work);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }
}
