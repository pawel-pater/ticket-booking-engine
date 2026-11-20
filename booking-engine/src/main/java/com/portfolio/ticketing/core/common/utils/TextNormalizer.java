package com.portfolio.ticketing.core.common.utils;

public final class TextNormalizer {
    private TextNormalizer() {}

    public static String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
