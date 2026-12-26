# ShopFlow Automation — Technical Interview Guide & Pitch Scripts

## Project Explanation Scripts

### 30-Second Introduction
> "ShopFlow is my personal flagship Java 21 hybrid test automation framework targeting an e-commerce web application. It combines Selenium 4 with Cucumber 7 BDD for UI workflows and REST Assured for API testing, orchestrated by TestNG. Instead of slow, brittle UI registration before every test, it provisions unique Datafaker accounts via REST APIs, validates UI and API consistency using `BigDecimal` assertions, runs in parallel using `ThreadLocal` WebDriver and Docker Selenium Grid 4, and enforces Checkstyle, PMD, CPD, and SpotBugs gates in Jenkins and GitHub Actions."

### Two-Minute Technical Explanation
> "I built ShopFlow to solve real test-automation bottlenecks: flaky waits, slow UI setup, shared mutable state, and opaque failures. On the UI side, I structured 11 Page Objects and 5 reusable Components using composition over inheritance, backed by strict explicit waits in `BasePage` with `Duration.ZERO` implicit wait. On the API side, I built domain clients extending `BaseApiClient` with isolated `RequestSpecification`s, `SanitizedLoggingFilter` for credential redaction, Jackson strict deserialization, and JSON Schema validation. Both layers collaborate in `@hybrid` Cucumber scenarios via PicoContainer-injected `ScenarioContext`, `TestAccountProvisioner`, and `CleanupCoordinator`, which guarantees `DELETE /deleteAccount` cleanup in `@After` even if the browser crashes. For scale and observability, `DriverFactory` manages `ThreadLocal` drivers with `BrowserOptionsFactory` and `RemoteWebDriver` `LocalFileDetector`, while `ExecutionEventCollector`, `FailureClassifier`, `ExecutionHistoryStore`, and `DashboardGenerator` produce versioned JSON history and a static HTML dashboard."

### Five-Minute Architecture Walkthrough
> "When Maven Wrapper or Jenkins triggers a build, `ConfigReader` resolves settings with `System Property > Environment Variable > application.properties` precedence and validates URLs, timeouts, and enums fail-fast. For `@ui` or `@hybrid` runs, TestNG's `@DataProvider(parallel = true)` dispatches scenarios to worker threads. In `Hooks.@Before`, MDC is populated with `scenarioId`, and `DriverFactory.initDriver()` creates an isolated `ThreadLocal` Chrome, Firefox, or Edge session (local or Grid). Hybrid steps call `TestAccountProvisioner.provisionAccount()`, which generates a unique `UserData` record via `TestDataFactory`, calls `POST /createAccount`, registers ownership in `ResourceRegistry`, and verifies creation via `GET /getUserDetailByEmail`. Selenium workflows then execute using Page Objects and Components, and cross-layer assertions validate UI state against API models. In `Hooks.@After`, failure screenshots are captured before `DriverFactory.quitDriver()`, `CleanupCoordinator` deletes owned accounts via API, `ExecutionEventCollector` records the result with `FailureClassifier`, and `@AfterAll` flushes ExtentReports, atomic JSON history, and `target/shopflow-dashboard.html`."

---

## Project-Specific Interview Questions & Answers

### Java, OOP & Concurrency
1. **Why did you use Java 21 `record`s for `UserData`, `ProductData`, and `CartItem`?**
   Immutable records prevent accidental mutation across workflow/assertion layers, and custom `toString()` in `UserData` and `PaymentData` redacts passwords and card numbers.
2. **Why is `ThreadLocal<WebDriver>` alone insufficient for parallel safety?**
   Every collaborator must also avoid shared mutable static state; ShopFlow pairs `ThreadLocal` in `DriverFactory` with PicoContainer scenario-scoped `ScenarioContext`, `ResourceRegistry`, and fresh `RequestSpecification`s per API call.
3. **What happens if `ThreadLocal.remove()` is skipped on teardown?**
   Reused TestNG pool threads retain stale driver or `ExtentTest` references; `DriverFactory.quitDriver()` and `Hooks.afterScenario()` clean up in `finally` blocks.
4. **Why use `BigDecimal` instead of `double` for prices in `ProductData` and `CartItem`?**
   Avoids IEEE-754 floating-point rounding drift during `unitPrice * quantity` checks in `MonetaryAssertions`.

### Selenium & BDD
5. **Why did you disable implicit waits (`Duration.ZERO`) in `DriverFactory`?**
   Mixing implicit and explicit waits multiplies timeouts and slows negative checks; `BasePage` and `WaitUtils` use strict explicit waits with `StaleElementReferenceException` ignored during polling.
6. **How did you handle `ProductCardComponent` without global locator collisions?**
   `ProductCardComponent` scopes `.productinfo p`, `.productinfo h2`, and `.productinfo a.add-to-cart` to a specific `.product-image-wrapper` root element.
7. **How does `Hooks` skip browser startup for `@api`-only scenarios?**
   `Hooks.beforeScenario` checks `@api` without `@ui`/`@hybrid` and skips `DriverFactory.initDriver()`.
8. **How do remote file uploads work over Selenium Grid?**
   `DriverFactory.createRemoteDriver` sets `remote.setFileDetector(new LocalFileDetector())` so `ContactUsPage.attachFile` streams local files to remote nodes.

### REST Assured & Hybrid Testing
9. **What contract quirk did you discover on `automationexercise.com/api`?**
   Endpoints return HTTP `200` with `Content-Type: text/html; charset=utf-8` even on `400`/`404`/`405` errors; `ApiAssertions` validates HTTP status and JSON `responseCode` separately, and `BaseApiClient` parses `response.asString()` explicitly.
10. **How do you prevent credential leakage in REST Assured logs?**
    `SanitizedLoggingFilter` replaces sensitive keys (`password`, `token`, `authorization`, `cookie`) with `****` instead of calling unrestricted `log().all()`.
11. **How do you handle uncertain account creation on network timeout?**
    `TestAccountProvisioner` marks the resource `CREATION_UNCERTAIN` and probes `GET /getUserDetailByEmail` before deciding whether cleanup is needed.

### CI/CD, Grid & Analytics
12. **How do you prevent Surefire from running API tests during UI runs?**
    `pom.xml` excludes `**/tests/api/**` from default Surefire and runs `suites/api-suite.xml` exclusively under `-Papi`.
13. **How does `FailureClassifier` avoid misclassifying infrastructure outages as flaky tests?**
    `FailureClassifier` unwraps root causes into categories like `NETWORK_FAILURE` or `BROWSER_STARTUP_FAILURE`, and `FlakinessAnalyzer` classifies those runs as `INFRASTRUCTURE_AFFECTED` rather than `SUSPECTED_FLAKY`.
14. **How did you measure parallel execution speedup?**
    Running the same 34-test `@ui and @smoke` suite on Chrome headless dropped Surefire elapsed time from `87.57 s` (1 worker) to `61.29 s` (2 workers) — `1.43x` speedup (`30.01%` reduction).
