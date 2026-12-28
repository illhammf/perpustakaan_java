package com.library.service;

import java.util.List;

import com.library.dao.BookDao;
import com.library.model.Book;

public class LibraryService {

    private final BookDao bookDao = new BookDao();

    public List<Book> getAllBooks() throws Exception {
        return bookDao.findAll();
    }

    public List<Book> searchBooksByTitle(String keyword) throws Exception {
        if (keyword == null || keyword.isBlank()) return bookDao.findAll();
        return bookDao.searchByTitle(keyword);
    }

    public void addBook(Book b) throws Exception {
        validateBook(b);
        bookDao.insert(b);
    }

    public void updateBook(Book b) throws Exception {
        if (b == null || b.getId() <= 0) throw new IllegalArgumentException("ID buku tidak valid.");
        validateBook(b);
        bookDao.update(b);
    }

    public void deleteBook(int id) throws Exception {
        if (id <= 0) throw new IllegalArgumentException("ID buku tidak valid.");
        bookDao.delete(id);
    }

    private void validateBook(Book b) {
        if (b == null) throw new IllegalArgumentException("Data buku kosong.");
        if (b.getTitle() == null || b.getTitle().isBlank()) throw new IllegalArgumentException("Judul wajib diisi.");
        if (b.getAuthor() == null || b.getAuthor().isBlank()) throw new IllegalArgumentException("Penulis wajib diisi.");
        if (b.getStock() < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        Integer year = b.getPublishYear();
        if (year != null && (year < 1900 || year > 2100)) throw new IllegalArgumentException("Tahun terbit harus antara 1900 dan 2100.");
    }
}
