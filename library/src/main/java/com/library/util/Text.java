package com.library.util;

public final class Text {
    private Text() {}

    public static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    public static String trimmed(String s) {
        return orEmpty(s).trim();
    }
}
