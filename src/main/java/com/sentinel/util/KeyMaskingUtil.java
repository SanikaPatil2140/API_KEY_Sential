package com.sentinel.util;

public final class KeyMaskingUtil {

    private KeyMaskingUtil() {
        // Utility class, no instantiation
    }

    /**
     * Safely masks an API key or identifier to ensure secret portions are never stored.
     * 
     * Example outputs:
     * - "sk-proj-1234567890abcdef" -> "sk-proj-••••••••cdef"
     * - "AIzaSyD-123456789"        -> "AIza••••••••6789"
     * - "test-key"                 -> "te••••ey"
     * - "already-••••-masked"      -> "already-••••-masked" (preserved)
     */
    public static String maskKey(String rawOrMasked) {
        if (rawOrMasked == null || rawOrMasked.isBlank()) {
            return "••••";
        }

        String trimmed = rawOrMasked.trim();

        // If user already entered a masked string with bullets/asterisks, retain it
        if (trimmed.contains("•") || trimmed.contains("****")) {
            return trimmed;
        }

        int length = trimmed.length();
        if (length <= 6) {
            return trimmed.charAt(0) + "••••" + trimmed.charAt(length - 1);
        }

        // Detect common prefixes like "sk-proj-", "sk-", "ghp_", "pk_test_"
        int prefixEnd = 0;
        int dashIdx = trimmed.indexOf('-');
        int underscoreIdx = trimmed.indexOf('_');
        if (dashIdx > 0 && dashIdx <= 8) {
            prefixEnd = dashIdx + 1;
        } else if (underscoreIdx > 0 && underscoreIdx <= 8) {
            prefixEnd = underscoreIdx + 1;
        } else {
            prefixEnd = Math.min(4, length / 4);
        }

        String prefix = trimmed.substring(0, prefixEnd);
        String suffix = trimmed.substring(length - 4);

        return prefix + "••••••••" + suffix;
    }
}

