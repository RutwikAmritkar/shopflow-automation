package com.shopflow.reporting.models;

import com.shopflow.reporting.classification.FailureCategory;

/**
 * Immutable execution result for a single logical Cucumber scenario or TestNG API invocation.
 */
public record ScenarioResult(
        String stableId,
        String name,
        String layer,
        String browser,
        String executionMode,
        String status,
        long durationMs,
        FailureCategory failureCategory,
        String failureMessage,
        String screenshotPath,
        String cleanupStatus
) {
}
