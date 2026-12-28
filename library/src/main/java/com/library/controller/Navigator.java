package com.library.controller;

import java.io.IOException;

import com.library.Session;
import com.library.util.DialogUtil;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

/** Pindah halaman di jendela yang sama. */
final class Navigator {
    private Navigator() {}

    /** Hanya isi scene yang diganti, supaya app.css yang menempel di scene tidak hilang. */
    static void open(Node source, String view) throws IOException {
        Parent root = FXMLLoader.load(Navigator.class.getResource("/com/library/view/" + view + ".fxml"));
        source.getScene().setRoot(root);
    }

    static void logout(Node source) {
        try {
            Session.clear();
            open(source, "Login");
        } catch (Exception ex) {
            DialogUtil.showError("Logout gagal", ex);
        }
    }

    /** Tampilkan atau sembunyikan panel beserta ruang yang ditempatinya. */
    static void setShown(Node pane, boolean shown) {
        pane.setVisible(shown);
        pane.setManaged(shown);
    }
}
