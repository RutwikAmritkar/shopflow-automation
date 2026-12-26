# Low-Level Design (LLD)

## Core Classes & Responsibilities
- **`ConfigReader`** (`com.shopflow.config`): Singleton with package-private constructor for unit-test injection; enforces `System Property > Environment Variable > application.properties` precedence and fail-fast URL/timeout/enum validation.
- **`DriverFactory` & `BrowserOptionsFactory`** (`com.shopflow.driver`): `ThreadLocal<WebDriver>` + `ThreadLocal<DriverSessionInfo>`, `Duration.ZERO` implicit wait, `LocalFileDetector` on `RemoteWebDriver`, and `finally` cleanup of `DRIVER`, `SESSION_INFO`, and MDC (`browser`, `sessionId`).
- **`TestAccountProvisioner` & `CleanupCoordinator`** (`com.shopflow.lifecycle`): Scenario-scoped PicoContainer beans managing `OwnedResource` states (`PENDING_CREATION` -> `CREATED` -> `CLEANED` / `CLEANUP_FAILED`), including `CREATION_UNCERTAIN` reconciliation via `GET /getUserDetailByEmail`.
- **`BaseApiClient` & Domain Clients** (`com.shopflow.api.clients`): Isolated `RequestSpecification` per call, `SanitizedLoggingFilter` masking credentials, and explicit `ObjectMapper` deserialization (`FAIL_ON_UNKNOWN_PROPERTIES=true`).
- **`ExecutionEventCollector` & `FailureClassifier`** (`com.shopflow.reporting`): Deduplicates results by `stableId`, classifies exceptions via unwrapped root-cause rules, persists atomic JSON to `target/history/`, and renders `target/shopflow-dashboard.html`.

```mermaid
sequenceDiagram
    participant Hooks
    participant Provisioner as TestAccountProvisioner
    participant Driver as DriverFactory
    participant Page as LoginPage / CheckoutPage
    participant Cleanup as CleanupCoordinator
    Hooks->>Driver: initDriver()
    Hooks->>Provisioner: provisionAccount()
    Provisioner->>Provisioner: POST /createAccount + GET /getUserDetailByEmail
    Page->>Driver: getDriver() & UI Actions
    Hooks->>Driver: captureScreenshot() on failure -> quitDriver()
    Hooks->>Cleanup: cleanupScenarioResources() (DELETE /deleteAccount)
    Hooks->>Hooks: publishReports() (Extent + History JSON + HTML Dashboard)
```
