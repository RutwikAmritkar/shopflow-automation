# Unified Reporting & Analytics Architecture

```mermaid
flowchart LR
    Cuke["Cucumber Scenarios (Hooks)"] --> Collector["ExecutionEventCollector (ConcurrentHashMap)"]
    TNG["TestNG API Tests (ApiExtentListener)"] --> Collector
    Collector --> Extent["ExtentManager (target/extent-report-*.html)"]
    Collector --> History["ExecutionHistoryStore (target/history/execution-*.json)"]
    Collector --> Dash["DashboardGenerator (target/shopflow-dashboard.html)"]
    History --> Flaky["FlakinessAnalyzer + MetricsCalculator"]
```

- **Stable Identity**: `cucumberStableId` (`uri::name::line`) and `testngStableId` (`class#method[param]`) prevent duplicate counting and correlate runs across builds.
- **Atomic Persistence**: `ExecutionHistoryStore` writes to `.tmp` before `Files.move(..., REPLACE_EXISTING)` and skips malformed or unsupported-schema JSON files.
- **HTML Safety**: `DashboardGenerator.escapeHtml` escapes `<`, `>`, `&`, `"`, `'` and uses zero remote CDNs.
