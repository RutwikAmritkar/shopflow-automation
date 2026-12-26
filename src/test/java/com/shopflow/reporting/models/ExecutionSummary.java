package com.shopflow.reporting.models;

import java.util.List;

/**
 * Versioned execution summary persisted to JSON history and rendered in the static HTML dashboard.
 */
public record ExecutionSummary(
        String schemaVersion,
        String executionId,
        String timestamp,
        String browser,
        String executionMode,
        long totalDurationMs,
        List<ScenarioResult> results
) {
    public static final String CURRENT_SCHEMA_VERSION = "1.0";
}
