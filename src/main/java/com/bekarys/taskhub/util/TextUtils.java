package com.bekarys.taskhub.util;

public final class TextUtils {

    private TextUtils() {
    }

    public static String normalizeRequired(String value) {
        return value.trim();
    }

    public static String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed;
    }
}
