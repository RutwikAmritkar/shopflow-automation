package com.shopflow.reporting.dashboard;

import com.shopflow.reporting.metrics.ExecutionMetrics;
import com.shopflow.reporting.metrics.MetricsCalculator;
import com.shopflow.reporting.models.ExecutionSummary;
import com.shopflow.reporting.models.ScenarioResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Generates a self-contained static HTML dashboard from verified ExecutionSummary data.
 */
public final class DashboardGenerator {

    private static final Logger log = LoggerFactory.getLogger(DashboardGenerator.class);
    private static final String HTML_TEMPLATE = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8"/>
              <title>ShopFlow Execution Dashboard</title>
              <style>
                body { font-family: system-ui, sans-serif; margin: 24px; background: #f8fafc; color: #0f172a; }
                .cards { display: flex; gap: 16px; flex-wrap: wrap; margin-bottom: 24px; }
                .card { background: #fff; border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px; }
                table { width: 100%; border-collapse: collapse; background: #fff; }
                th, td { padding: 10px; border: 1px solid #e2e8f0; text-align: left; font-size: 14px; }
                th { background: #f1f5f9; }
              </style>
            </head>
            <body>
              <h1>ShopFlow Automation Dashboard ({{EXEC_ID}})</h1>
              <div class="cards">
                <div class="card"><strong>Executed</strong><div>{{EXECUTED}}</div></div>
                <div class="card"><strong>Passed</strong><div>{{PASSED}}</div></div>
                <div class="card"><strong>Failed</strong><div>{{FAILED}}</div></div>
                <div class="card"><strong>Pass Rate</strong><div>{{PASS_RATE}}</div></div>
                <div class="card"><strong>Median</strong><div>{{MEDIAN}} ms</div></div>
                <div class="card"><strong>Readiness</strong><div>{{READINESS}}</div></div>
              </div>
              <table>
                <thead>
                  <tr><th>Scenario</th><th>Layer</th><th>Browser</th>
                  <th>Status</th><th>Duration</th><th>Failure Category</th><th>Cleanup</th></tr>
                </thead>
                <tbody>
            {{ROWS}}
                </tbody>
              </table>
            </body>
            </html>
            """;

    private DashboardGenerator() {
    }

    public static Path generate(ExecutionSummary summary, Path outputFile) {
        ExecutionMetrics metrics = MetricsCalculator.calculate(summary.results());
        String rows = buildRowsHtml(summary.results());
        String html = buildHtmlDocument(summary, metrics, rows);
        try {
            Path parent = outputFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(outputFile, html);
            return outputFile;
        } catch (IOException e) {
            log.warn("Failed to write HTML dashboard: {}", e.getMessage());
            return null;
        }
    }

    private static String buildRowsHtml(List<ScenarioResult> results) {
        StringBuilder rows = new StringBuilder();
        for (ScenarioResult r : results) {
            String category = r.failureCategory() != null ? r.failureCategory().name() : "-";
            rows.append("<tr>")
                    .append("<td>").append(escapeHtml(r.name())).append("</td>")
                    .append("<td>").append(escapeHtml(r.layer())).append("</td>")
                    .append("<td>").append(escapeHtml(r.browser())).append("</td>")
                    .append("<td>").append(escapeHtml(r.status())).append("</td>")
                    .append("<td>").append(r.durationMs()).append(" ms</td>")
                    .append("<td>").append(category).append("</td>")
                    .append("<td>").append(escapeHtml(r.cleanupStatus())).append("</td>")
                    .append("</tr>\n");
        }
        return rows.toString();
    }

    private static String buildHtmlDocument(
            ExecutionSummary summary, ExecutionMetrics metrics, String rows) {
        String passRateDisplay = metrics.passRatePercent() != null
                ? String.format(Locale.US, "%.1f%%", metrics.passRatePercent())
                : "N/A";
        String readiness = (metrics.failed() == 0 && metrics.totalExecuted() > 0) ? "PASS" : "FAIL";

        return HTML_TEMPLATE
                .replace("{{EXEC_ID}}", escapeHtml(summary.executionId()))
                .replace("{{EXECUTED}}", String.valueOf(metrics.totalExecuted()))
                .replace("{{PASSED}}", String.valueOf(metrics.passed()))
                .replace("{{FAILED}}", String.valueOf(metrics.failed()))
                .replace("{{PASS_RATE}}", passRateDisplay)
                .replace("{{MEDIAN}}", String.valueOf(metrics.medianDurationMs()))
                .replace("{{READINESS}}", readiness)
                .replace("{{ROWS}}", rows);
    }

    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
