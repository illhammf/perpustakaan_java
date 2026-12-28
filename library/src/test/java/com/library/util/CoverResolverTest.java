package com.library.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CoverResolverTest {
    private static final int TANPA_COVER_BAWAAN = 9999;

    private static String resolve(String path, int id) {
        return CoverResolver.resolve(path, id).map(URL::toString).orElse("");
    }

    @Test
    void pathRelatifDicariDiFolderAssets() {
        assertTrue(resolve("covers/book_2.jpeg", TANPA_COVER_BAWAAN).endsWith("/assets/covers/book_2.jpeg"));
    }

    @Test
    void pathResourceLengkapDidukung() {
        assertTrue(resolve("/com/library/assets/covers/book_3.jpeg", TANPA_COVER_BAWAAN).endsWith("/covers/book_3.jpeg"));
    }

    @Test
    void fileDiKomputerDidukung(@TempDir Path dir) throws Exception {
        Path file = Files.createFile(dir.resolve("cover baru.png"));
        assertEquals(file.toUri().toURL().toString(), resolve(file.toString(), TANPA_COVER_BAWAAN));
    }

    @Test
    void pathTidakDitemukanMemakaiCoverBawaanSesuaiId() {
        assertTrue(resolve("/com/library/assets/covers/tidak_ada.png", 1).endsWith("/covers/book_1.jpeg"));
    }

    @Test
    void pathKosongMemakaiCoverBawaanSesuaiId() {
        assertTrue(resolve(null, 4).endsWith("/covers/book_4.jpeg"));
    }

    @Test
    void tanpaCoverSamaSekaliHasilnyaKosong() {
        assertEquals("", resolve("  ", TANPA_COVER_BAWAAN));
    }
}
