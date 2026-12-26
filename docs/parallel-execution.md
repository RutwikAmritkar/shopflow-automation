# Parallel Execution & Thread Safety

## Concurrency Architecture

- **Cucumber + TestNG**: `TestRunner` uses `@DataProvider(parallel = true)` controlled by Surefire's `dataproviderthreadcount=${parallel.threads}` (avoiding double-parallelism with Surefire `<parallel>`).
- **ThreadLocal WebDriver**: `DriverFactory` stores `WebDriver` and `DriverSessionInfo` in `ThreadLocal` and clears both (plus MDC `browser` and `sessionId`) inside `finally` in `quitDriver()`.
- **Scenario Isolation**: PicoContainer injects a fresh `ScenarioContext`, `ResourceRegistry`, `TestAccountProvisioner`, and `CleanupCoordinator` per scenario.
- **API Isolation**: `RequestSpecFactory` creates a fresh `RequestSpecification` per HTTP call without mutating global `RestAssured` static state.

```mermaid
flowchart TD
    Pool["TestNG DataProvider Pool (parallel.threads=2)"] --> W1["Worker 1: ScenarioContext A + ThreadLocal Driver A"]
    Pool --> W2["Worker 2: ScenarioContext B + ThreadLocal Driver B"]
    W1 --> R1["extent-report-chrome.html + MDC [scenario=A, session=S1]"]
    W2 --> R2["extent-report-chrome.html + MDC [scenario=B, session=S2]"]
```
