package com.shopflow.reporting.collectors;

import com.shopflow.config.ConfigReader;
import com.shopflow.reporting.dashboard.DashboardGenerator;
import com.shopflow.reporting.history.ExecutionHistoryStore;
import com.shopflow.reporting.models.ExecutionSummary;
import com.shopflow.reporting.models.ScenarioResult;
import com.shopflow.utils.ExtentManager;
import io.cucumber.java.Scenario;
import org.testng.ITestResult;

import java.nio.file.Path;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe collector aggregating logical scenario and API test results without duplicates.
 */
public final class ExecutionEventCollector {

    private static final ExecutionEventCollector INSTANCE = new ExecutionEventCollector();

    private final String executionId = UUID.randomUUID().toString().substring(0, 8);
    private final long suiteStartMs = System.currentTimeMillis();
    private final Map<String, ScenarioResult> resultsById = new ConcurrentHashMap<>();

    private ExecutionEventCollector() {
    }

    public static ExecutionEventCollector getInstance() {
        return INSTANCE;
    }

    public static String cucumberStableId(Scenario scenario) {
        return scenario.getUri() + "::" + scenario.getName() + "::L" + scenario.getLine();
    }

    public static String testngStableId(ITestResult result) {
        String base = result.getTestClass().getName() + "#" + result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            return base + "[" + params[0] + "]";
        }
        return base;
    }

    public void record(ScenarioResult result) {
        resultsById.put(result.stableId(), result);
    }

    public List<ScenarioResult> getResults() {
        List<ScenarioResult> list = new ArrayList<>(resultsById.values());
        list.sort(Comparator.comparing(ScenarioResult::name));
        return list;
    }

    public ExecutionSummary buildSummary() {
        ConfigReader config = ConfigReader.getInstance();
        return new ExecutionSummary(
                ExecutionSummary.CURRENT_SCHEMA_VERSION,
                executionId,
                Instant.now().toString(),
                config.getBrowser().getKey(),
                config.getExecutionMode().getKey(),
                System.currentTimeMillis() - suiteStartMs,
                getResults());
    }

    public void clear() {
        resultsById.clear();
    }

    public void publishReports() {
        ExtentManager.flushReport();
        ExecutionSummary summary = buildSummary();
        if (!summary.results().isEmpty()) {
            new ExecutionHistoryStore().save(summary);
            DashboardGenerator.generate(summary, Path.of("target", "shopflow-dashboard.html"));
        }
    }
}
