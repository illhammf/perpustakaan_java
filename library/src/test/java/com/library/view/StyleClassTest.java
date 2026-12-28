package com.library.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StyleClassTest {
    private static final Path VIEW = Path.of("src/main/resources/com/library/view");

    @ParameterizedTest
    @ValueSource(strings = {"Admin", "Mahasiswa", "Pustakawan"})
    void semuaStyleDashboardAda(String view) throws Exception {
        assertEquals(Set.of(), missing(view, "app.css", "dashboard.css"));
    }

    @Test
    void semuaStyleLoginAda() throws Exception {
        assertEquals(Set.of(), missing("Login", "app.css"));
    }

    /** Style topbar berteks putih, jadi tidak terlihat di area konten yang putih. */
    @ParameterizedTest
    @ValueSource(strings = {"Admin", "Mahasiswa", "Pustakawan"})
    void areaKontenTidakMemakaiStyleTopbar(String view) throws Exception {
        String fxml = Files.readString(VIEW.resolve(view + ".fxml"));
        assertFalse(fxml.substring(fxml.indexOf("<center>")).contains("styleClass=\"topbar-"));
    }

    private static Set<String> missing(String view, String... cssFiles) throws Exception {
        String css = "";
        for (String f : cssFiles) css += Files.readString(VIEW.resolve(f));
        String fxml = Files.readString(VIEW.resolve(view + ".fxml")).replaceAll("(?s)<!--.*?-->", "");
        Set<String> missing = new TreeSet<>();
        Matcher m = Pattern.compile("styleClass=\"([^\"]+)\"").matcher(fxml);
        while (m.find()) {
            if (!Pattern.compile("\\." + Pattern.quote(m.group(1)) + "(?![\\w-])").matcher(css).find()) missing.add(m.group(1));
        }
        return missing;
    }
}
