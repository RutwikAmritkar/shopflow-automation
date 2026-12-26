package com.shopflow.reporting.metrics;

import com.shopflow.reporting.classification.FailureCategory;
import com.shopflow.reporting.models.ScenarioResult;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Computes pass rates, median duration, layer counts, and failure distributions
 * while handling zero denominators explicitly.
 */
public final class MetricsCalculator {

    private MetricsCalculator() {
    }

    public static ExecutionMetrics calculate(List<ScenarioResult> results) {
        if (results == null || results.isEmpty()) {
            return new ExecutionMetrics(0, 0, 0, 0, null, 0L, Map.of(), Map.of());
        }

        int passed = (int) results.stream().filter(r -> "PASSED".equalsIgnoreCase(r.status())).count();
        int failed = (int) results.stream().filter(r -> "FAILED".equalsIgnoreCase(r.status())).count();
        int skipped = (int) results.stream().filter(r -> "SKIPPED".equalsIgnoreCase(r.status())).count();
        int eligible = passed + failed;
        Double passRate = eligible > 0 ? passed * 100.0 / eligible : null;

        List<Long> sortedDurations = results.stream()
                .map(ScenarioResult::durationMs)
                .sorted()
                .toList();
        long median = sortedDurations.get(sortedDurations.size() / 2);

        Map<String, Long> byLayer = results.stream()
                .collect(Collectors.groupingBy(ScenarioResult::layer, Collectors.counting()));
        Map<FailureCategory, Long> byFailure = results.stream()
                .filter(r -> "FAILED".equalsIgnoreCase(r.status()) && r.failureCategory() != null)
                .collect(Collectors.groupingBy(ScenarioResult::failureCategory, Collectors.counting()));

        return new ExecutionMetrics(
                results.size(), passed, failed, skipped, passRate, median, byLayer, byFailure);
    }
}
