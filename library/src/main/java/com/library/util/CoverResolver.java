package com.library.util;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;

/** Mencari gambar cover: dari cover_path dulu, lalu cover bawaan assets/covers/book_{id}. */
public final class CoverResolver {
    private static final String ASSETS = "/com/library/assets/";
    private static final String[] EXTENSIONS = {"jpg", "jpeg", "png"};

    private CoverResolver() {}

    public static Optional<URL> resolve(String coverPath, int bookId) {
        URL url = coverPath == null || coverPath.isBlank() ? null : fromPath(coverPath.trim());
        for (int i = 0; url == null && i < EXTENSIONS.length; i++) {
            url = CoverResolver.class.getResource(ASSETS + "covers/book_" + bookId + "." + EXTENSIONS[i]);
        }
        return Optional.ofNullable(url);
    }

    private static URL fromPath(String coverPath) {
        try {
            Path file = Path.of(coverPath);
            if (file.isAbsolute() && Files.isRegularFile(file)) return file.toUri().toURL();
        } catch (InvalidPathException | MalformedURLException ex) {
            // bukan path file yang valid, coba sebagai resource di bawah
        }
        return CoverResolver.class.getResource(coverPath.startsWith("/") ? coverPath : ASSETS + coverPath);
    }
}
