package com.library;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import com.library.config.Db;

/**
 * Database khusus testing. Isinya DIHAPUS dan dibuat ulang tiap test, jadi nama database wajib
 * berakhiran "_test". Aktifkan dengan -Dtest.db.url=jdbc:postgresql://localhost:5432/perpustakaan_test
 */
public final class TestDb {
    public static final String PROPERTY = "test.db.url";

    private TestDb() {}

    public static void reset() throws Exception {
        String url = System.getProperty(PROPERTY);
        if (!url.endsWith("_test")) throw new IllegalStateException("Nama database test harus berakhiran _test: " + url);
        System.setProperty("db.url", url);
        exec(Files.readString(Path.of("../docs/perpustakaan_kampus.sql")));
    }

    public static void exec(String sql) throws Exception {
        try (Connection c = Db.getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public static int queryInt(String sql) throws Exception {
        try (Connection c = Db.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
