package com.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Koneksi database. Pengaturannya dibaca dari src/main/resources/db.properties yang tidak ikut Git
 * (salin dari db.properties.example). Bisa ditimpa lewat -Ddb.url / -Ddb.user / -Ddb.password.
 */
public class Db {
    private static final Properties FILE = loadFile();

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                setting(FILE, "db.url"), setting(FILE, "db.user"), setting(FILE, "db.password"));
    }

    /** Menjalankan beberapa query sebagai satu transaksi: semua berhasil, atau semua dibatalkan. */
    public static void inTransaction(TransactionWork work) throws Exception {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                work.run(conn);
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @FunctionalInterface
    public interface TransactionWork {
        void run(Connection conn) throws Exception;
    }

    static String setting(Properties file, String key) throws SQLException {
        String value = System.getProperty(key, file.getProperty(key));
        if (value == null) {
            throw new SQLException("Pengaturan " + key + " belum ada. Salin db.properties.example menjadi "
                    + "db.properties di library/src/main/resources, lalu isi sesuai PostgreSQL kamu.");
        }
        return value;
    }

    private static Properties loadFile() {
        Properties file = new Properties();
        try (InputStream in = Db.class.getResourceAsStream("/db.properties")) {
            if (in != null) file.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return file;
    }
}
