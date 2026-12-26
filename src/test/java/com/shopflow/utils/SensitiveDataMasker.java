package com.shopflow.utils;

import java.util.regex.Pattern;

/**
 * Utility for redacting credentials, tokens, and sensitive fields from logs and diagnostics.
 */
public final class SensitiveDataMasker {

    private static final String MASK = "****";
    private static final Pattern KEY_VALUE_SECRET = Pattern.compile(
            "(?i)(password|passwd|pwd|secret|token|api[_-]?key|authorization)\\s*([=:])\\s*([^\\s,;\"'&]+)");
    private static final Pattern BEARER_TOKEN = Pattern.compile(
            "(?i)(Bearer)\\s+([A-Za-z0-9\\-._~+/]+=*)");

    private SensitiveDataMasker() {
    }

    public static String mask(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        String masked = BEARER_TOKEN.matcher(input).replaceAll("$1 " + MASK);
        return KEY_VALUE_SECRET.matcher(masked).replaceAll("$1$2" + MASK);
    }

    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return email;
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return MASK;
        }
        return email.charAt(0) + MASK + email.substring(atIndex);
    }
}
