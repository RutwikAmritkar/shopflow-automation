package com.shopflow.config;

import java.util.Arrays;

/**
 * Execution modes controlling whether WebDriver runs locally or against a remote Selenium Grid.
 */
public enum ExecutionMode {
    LOCAL("local"),
    GRID("grid");

    private final String key;

    ExecutionMode(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static ExecutionMode fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Execution mode must not be null or blank");
        }
        String normalized = value.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(m -> m.key.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported execution.mode: '" + value + "'. Supported values: local, grid"));
    }
}
