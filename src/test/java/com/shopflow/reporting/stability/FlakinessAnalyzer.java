package com.shopflow.reporting.stability;

import com.shopflow.reporting.classification.FailureCategory;
import com.shopflow.reporting.models.ExecutionSummary;
import com.shopflow.reporting.models.ScenarioResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyzes comparable historical runs per stable scenario identifier and browser
 * to classify stability without conflating infrastructure outages with test flakiness.
 */
public final class FlakinessAnalyzer {

    public static final int MIN_COMPARABLE_RUNS = 5;

    private FlakinessAnalyzer() {
    }

    public static Map<String, StabilityState> analyze(
            List<ExecutionSummary> history, String targetBrowser) {
        Map<String, List<ScenarioResult>> grouped = new LinkedHashMap<>();
        for (ExecutionSummary summary : history) {
            if (targetBrowser != null && !targetBrowser.equalsIgnoreCase(summary.browser())) {
                continue;
            }
            for (ScenarioResult result : summary.results()) {
                grouped.computeIfAbsent(result.stableId(), k -> new ArrayList<>()).add(result);
            }
        }

        Map<String, StabilityState> states = new LinkedHashMap<>();
        for (Map.Entry<String, List<ScenarioResult>> entry : grouped.entrySet()) {
            states.put(entry.getKey(), classifyScenario(entry.getValue()));
        }
        return states;
    }

    private static StabilityState classifyScenario(List<ScenarioResult> runs) {
        if (runs.size() < MIN_COMPARABLE_RUNS) {
            return StabilityState.INSUFFICIENT_HISTORY;
        }
        boolean anyInfra = runs.stream().anyMatch(r -> isInfrastructureFailure(r.failureCategory()));
        if (anyInfra) {
            return StabilityState.INFRASTRUCTURE_AFFECTED;
        }
        long passes = runs.stream().filter(r -> "PASSED".equalsIgnoreCase(r.status())).count();
        long fails = runs.stream().filter(r -> "FAILED".equalsIgnoreCase(r.status())).count();
        if (fails == 0) {
            return StabilityState.STABLE_IN_OBSERVED_SAMPLE;
        }
        if (passes == 0) {
            return StabilityState.CONSISTENTLY_FAILING;
        }
        return StabilityState.SUSPECTED_FLAKY;
    }

    private static boolean isInfrastructureFailure(FailureCategory category) {
        return category == FailureCategory.GRID_INFRASTRUCTURE_FAILURE
                || category == FailureCategory.NETWORK_FAILURE
                || category == FailureCategory.BROWSER_STARTUP_FAILURE;
    }
}
