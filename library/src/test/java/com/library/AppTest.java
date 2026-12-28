package com.library;

import static org.junit.jupiter.api.Assertions.assertFalse;

import javafx.application.Application;
import org.junit.jupiter.api.Test;

class AppTest {

    /** Java menolak menjalankan main class turunan Application dari classpath (tombol Run di VS Code). */
    @Test
    void appBisaDijalankanDariClasspath() {
        assertFalse(Application.class.isAssignableFrom(App.class));
    }
}
