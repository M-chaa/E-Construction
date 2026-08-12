package com.econstruction.enums;

import java.util.Locale;

public enum PreferredLanguage {

    FRENCH("fr"),
    ARABIC("ar");

    private final String code;

    PreferredLanguage(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public Locale toLocale() {
        return Locale.forLanguageTag(code);
    }

    public static PreferredLanguage fromCode(String code) {
        if (code == null) {
            return FRENCH;
        }
        return switch (code.trim().toLowerCase(Locale.ROOT)) {
            case "fr" -> FRENCH;
            case "ar" -> ARABIC;
            default -> throw new IllegalArgumentException(code);
        };
    }
}
