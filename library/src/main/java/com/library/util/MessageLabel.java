package com.library.util;

import javafx.scene.control.Label;

/** Pesan singkat berwarna di atas tabel: hijau untuk sukses, merah untuk gagal. */
public final class MessageLabel {
    private MessageLabel() {}

    public static void ok(Label label, String message) {
        show(label, message, "#16a34a");
    }

    public static void error(Label label, String message) {
        show(label, message, "#ef4444");
    }

    public static void clear(Label label) {
        label.setText("");
    }

    private static void show(Label label, String message, String color) {
        label.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: 800;");
        label.setText(message);
    }
}
