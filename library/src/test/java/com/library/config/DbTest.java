package com.library.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Properties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class DbTest {
    private static final String KEY = "db.contoh";
    private final Properties file = new Properties();

    @AfterEach
    void clear() {
        System.clearProperty(KEY);
    }

    @Test
    void nilaiDiambilDariFile() throws Exception {
        file.setProperty(KEY, "dari-file");
        assertEquals("dari-file", Db.setting(file, KEY));
    }

    @Test
    void systemPropertyMenimpaFile() throws Exception {
        file.setProperty(KEY, "dari-file");
        System.setProperty(KEY, "dari-system");
        assertEquals("dari-system", Db.setting(file, KEY));
    }

    @Test
    void konfigurasiYangBelumAdaMemberiPetunjuk() {
        SQLException ex = assertThrows(SQLException.class, () -> Db.setting(file, KEY));
        assertTrue(ex.getMessage().contains("db.properties.example"), ex.getMessage());
    }
}
