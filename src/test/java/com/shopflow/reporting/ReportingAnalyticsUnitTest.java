package com.shopflow.reporting;

import com.shopflow.reporting.classification.FailureCategory;
import com.shopflow.reporting.classification.FailureClassifier;
import com.shopflow.reporting.collectors.ExecutionEventCollector;
import com.shopflow.reporting.dashboard.DashboardGenerator;
import com.shopflow.reporting.history.ExecutionHistoryStore;
import com.shopflow.reporting.metrics.ExecutionMetrics;
import com.shopflow.reporting.metrics.MetricsCalculator;
import com.shopflow.reporting.models.ExecutionSummary;
import com.shopflow.reporting.models.ScenarioResult;
import com.shopflow.reporting.stability.FlakinessAnalyzer;
import com.shopflow.reporting.stability.StabilityState;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.testng.annotations.Test;

import java.net.ConnectException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ReportingAnalyticsUnitTest {

    @Test
    public void classifiesExceptionsDeterministically() {
        assertThat(FailureClassifier.classify(new AssertionError("mismatch")).category())
                .isEqualTo(FailureCategory.BUSINESS_ASSERTION_FAILURE);
        assertThat(FailureClassifier.classify(new TimeoutException("wait")).category())
                .isEqualTo(FailureCategory.UI_SYNCHRONIZATION_FAILURE);
        assertThat(FailureClassifier.classify(new NoSuchElementException("missing")).category())
                .isEqualTo(FailureCategory.UI_LOCATOR_FAILURE);
        assertThat(FailureClassifier.classify(new RuntimeException(new ConnectException("refused"))).category())
                .isEqualTo(FailureCategory.NETWORK_FAILURE);
        assertThat(FailureClassifier.classify(null).category())
                .isEqualTo(FailureCategory.UNKNOWN_FAILURE);
    }

    @Test
    public void calculatesMetricsAndHandlesZeroDenominator() {
        ExecutionMetrics empty = MetricsCalculator.calculate(List.of());
        assertThat(empty.passRatePercent()).isNull();

        List<ScenarioResult> sample = List.of(
                result("id-1", "PASSED", 1000, null),
                result("id-2", "FAILED", 3000, FailureCategory.BUSINESS_ASSERTION_FAILURE),
                result("id-3", "PASSED", 2000, null));
        ExecutionMetrics metrics = MetricsCalculator.calculate(sample);
        assertThat(metrics.totalExecuted()).isEqualTo(3);
        assertThat(metrics.passed()).isEqualTo(2);
        assertThat(metrics.failed()).isEqualTo(1);
        assertThat(metrics.medianDurationMs()).isEqualTo(2000);
        assertThat(metrics.passRatePercent()).isBetween(66.6, 66.7);
    }

    @Test
    public void detectsFlakinessAndExcludesInfrastructureOutages() {
        List<ExecutionSummary> history = List.of(
                summary("e1", result("s1", "PASSED", 100, null), result("s2", "PASSED", 100, null)),
                summary("e2", result("s1", "FAILED", 100, FailureCategory.UI_SYNCHRONIZATION_FAILURE),
                        result("s2", "FAILED", 100, FailureCategory.NETWORK_FAILURE)),
                summary("e3", result("s1", "PASSED", 100, null), result("s2", "PASSED", 100, null)),
                summary("e4", result("s1", "PASSED", 100, null), result("s2", "PASSED", 100, null)),
                summary("e5", result("s1", "PASSED", 100, null), result("s2", "PASSED", 100, null)));

        Map<String, StabilityState> states = FlakinessAnalyzer.analyze(history, "chrome");
        assertThat(states.get("s1")).isEqualTo(StabilityState.SUSPECTED_FLAKY);
        assertThat(states.get("s2")).isEqualTo(StabilityState.INFRASTRUCTURE_AFFECTED);

        Map<String, StabilityState> insufficient = FlakinessAnalyzer.analyze(history.subList(0, 2), "chrome");
        assertThat(insufficient.get("s1")).isEqualTo(StabilityState.INSUFFICIENT_HISTORY);
    }

    @Test
    public void persistsHistoryAndSkipsUnsupportedOrMalformedFiles() throws Exception {
        Path tempDir = Files.createTempDirectory("shopflow-history-");
        ExecutionHistoryStore store = new ExecutionHistoryStore(tempDir);
        ExecutionSummary summary = summary("exec-1", result("s1", "PASSED", 500, null));
        store.save(summary);
        Files.writeString(tempDir.resolve("bad.json"), "{broken");
        Files.writeString(tempDir.resolve("old.json"), "{\"schemaVersion\":\"0.1\",\"results\":[]}");

        List<ExecutionSummary> loaded = store.loadAll();
        assertThat(loaded).hasSize(1);
        assertThat(loaded.get(0).executionId()).isEqualTo("exec-1");
    }

    @Test
    public void generatesEscapedStaticHtmlDashboard() throws Exception {
        Path tempHtml = Files.createTempFile("shopflow-dash-", ".html");
        ExecutionSummary summary = summary(
                "dash-1", result("s1", "<script>alert(1)</script>", 400, null));
        DashboardGenerator.generate(summary, tempHtml);

        String content = Files.readString(tempHtml);
        assertThat(content)
                .doesNotContain("<script>alert(1)</script>")
                .contains("&lt;script&gt;alert(1)&lt;/script&gt;")
                .contains("dash-1");
        Files.deleteIfExists(tempHtml);
    }

    @Test
    public void collectorDeduplicatesByStableId() {
        ExecutionEventCollector collector = ExecutionEventCollector.getInstance();
        collector.clear();
        collector.record(result("dup-1", "PASSED", 100, null));
        collector.record(result("dup-1", "FAILED", 200, FailureCategory.BUSINESS_ASSERTION_FAILURE));
        assertThat(collector.getResults()).hasSize(1);
        collector.clear();
    }

    private static ScenarioResult result(
            String id, String status, long durationMs, FailureCategory category) {
        return new ScenarioResult(
                id, status.contains("<") ? status : "Scenario-" + id,
                "HYBRID", "chrome", "local", status, durationMs, category, null, null, "CLEANED");
    }

    private static ExecutionSummary summary(String id, ScenarioResult... results) {
        return new ExecutionSummary(
                ExecutionSummary.CURRENT_SCHEMA_VERSION,
                id, "2026-12-26T14:00:00Z", "chrome", "local", 1000, List.of(results));
    }
}
