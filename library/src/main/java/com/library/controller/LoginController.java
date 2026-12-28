package com.library.controller;

import com.library.Session;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.util.DialogUtil;
import com.library.util.Text;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = Text.trimmed(usernameField.getText());
        String password = Text.orEmpty(passwordField.getText());

        errorLabel.setText(validate(username, password));
        if (!errorLabel.getText().isEmpty()) return;

        try {
            User user = authService.login(username, password);
            if (user == null) {
                errorLabel.setText("Username atau password salah.");
                return;
            }

            String view = dashboardFor(user.getRoleName());
            if (view == null) {
                DialogUtil.showError("Error", "Role tidak dikenali: " + user.getRoleName());
                return;
            }

            Session.setCurrentUser(user);
            Navigator.open((Node) event.getSource(), view);
        } catch (Exception ex) {
            ex.printStackTrace();
            DialogUtil.showError("Error Sistem", "Terjadi kesalahan saat login.\nSilakan coba lagi.");
        }
    }

    private static String validate(String username, String password) {
        if (username.isEmpty() && password.isEmpty()) return "Username dan password wajib diisi.";
        if (username.isEmpty()) return "Username tidak boleh kosong.";
        if (password.isEmpty()) return "Password tidak boleh kosong.";
        return "";
    }

    private static String dashboardFor(String role) {
        return switch (Text.orEmpty(role).toUpperCase()) {
            case "ADMIN" -> "Admin";
            case "PUSTAKAWAN" -> "Pustakawan";
            case "MAHASISWA" -> "Mahasiswa";
            default -> null;
        };
    }

    @FXML
    public void handleForgotPassword() {
        DialogUtil.showInfo("Lupa Password", "Silakan hubungi Admin untuk reset password.");
    }

    @FXML
    public void handleGoogleLogin() {
        DialogUtil.showInfo("Info", "Login Google belum tersedia pada versi ini.");
    }
}
