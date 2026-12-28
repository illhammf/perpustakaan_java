package com.library;

import javafx.application.Application;

/**
 * Titik masuk aplikasi (Run file ini).
 * Sengaja tidak "extends Application": Java menolak main class seperti itu kalau JavaFX ada di
 * classpath ("JavaFX runtime components are missing").
 */
public class App {
    public static void main(String[] args) {
        Application.launch(LibraryApp.class, args);
    }
}
