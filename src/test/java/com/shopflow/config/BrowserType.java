package com.shopflow.config;

import java.util.Arrays;

/**
 * Supported browser targets for UI test execution.
 */
public enum BrowserType {
    CHROME("chrome"),
    FIREFOX("firefox"),
    EDGE("edge");

    private final String key;

    BrowserType(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static BrowserType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Browser type must not be null or blank");
        }
        String normalized = value.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(b -> b.key.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported browser: '" + value + "'. Supported values: chrome, firefox, edge"));
    }
}
