package com.shopflow.reporting.metrics;

import com.shopflow.reporting.classification.FailureCategory;

import java.util.Map;

/**
 * Aggregated execution metrics computed from ExecutionSummary results.
 */
public record ExecutionMetrics(
        int totalExecuted,
        int passed,
        int failed,
        int skipped,
        Double passRatePercent,
        long medianDurationMs,
        Map<String, Long> layerCounts,
        Map<FailureCategory, Long> failureDistribution
) {
}
