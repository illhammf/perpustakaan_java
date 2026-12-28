package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.library.config.Db;
import com.library.model.Book;

public class BookDao {

    private static final String UNIQUE_VIOLATION = "23505";
    private static final String SELECT =
            "SELECT id, title, author, stock, cover_path, description, isbn, publisher, publish_year, category FROM books ";

    public List<Book> findAll() throws Exception {
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "ORDER BY id ASC")) {
            return readBooks(ps);
        }
    }

    public List<Book> searchByTitle(String keyword) throws Exception {
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "WHERE lower(title) LIKE ? ORDER BY id ASC")) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            return readBooks(ps);
        }
    }

    public void insert(Book b) throws Exception {
        String sql = """
            INSERT INTO books(title, author, stock, cover_path, description, isbn, publisher, publish_year, category)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setFields(ps, b);
            save(ps);
        }
    }

    public void update(Book b) throws Exception {
        String sql = """
            UPDATE books
            SET title=?, author=?, stock=?, cover_path=?, description=?, isbn=?, publisher=?, publish_year=?, category=?
            WHERE id=?
        """;
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setFields(ps, b);
            ps.setInt(10, b.getId());
            save(ps);
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static List<Book> readBooks(PreparedStatement ps) throws SQLException {
        List<Book> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Book b = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("stock"),
                        rs.getString("cover_path"),
                        rs.getString("description")
                );
                b.setIsbn(rs.getString("isbn"));
                b.setPublisher(rs.getString("publisher"));
                b.setPublishYear(rs.getObject("publish_year", Integer.class));
                b.setCategory(rs.getString("category"));
                list.add(b);
            }
        }
        return list;
    }

    private static void setFields(PreparedStatement ps, Book b) throws SQLException {
        ps.setString(1, b.getTitle());
        ps.setString(2, b.getAuthor());
        ps.setInt(3, b.getStock());
        ps.setString(4, blankToNull(b.getCoverPath()));
        ps.setString(5, b.getDescription());
        ps.setString(6, blankToNull(b.getIsbn())); // ISBN unik: string kosong akan dianggap duplikat
        ps.setString(7, blankToNull(b.getPublisher()));
        ps.setObject(8, b.getPublishYear(), Types.INTEGER);
        ps.setString(9, blankToNull(b.getCategory()));
    }

    private static void save(PreparedStatement ps) throws SQLException {
        try {
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (UNIQUE_VIOLATION.equals(ex.getSQLState())) {
                throw new IllegalStateException("ISBN sudah dipakai buku lain.", ex);
            }
            throw ex;
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
