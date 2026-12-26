# ShopFlow — Hybrid Test Automation Framework

A Java 21 UI, API, and hybrid test automation framework for e-commerce workflows, built with **Selenium WebDriver 4**, **Cucumber 7 BDD**, **TestNG**, **REST Assured**, **Docker Selenium Grid**, and **Jenkins CI/CD**.

**Author:** Rutwik Amritkar | **Application Under Test:** [Automation Exercise](https://automationexercise.com) | **Status:** Personal Portfolio Project (`v1.0.0-rc1` Ready)

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.27.0-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-7.20.1-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-7.10.2-FF6C37)
![REST Assured](https://img.shields.io/badge/REST%20Assured-5.5.0-008080)
![Maven](https://img.shields.io/badge/Maven%20Wrapper-3.9.11-C71A36?logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Selenium%20Grid-4.27.0-2496ED?logo=docker&logoColor=white)

---

## Key Engineering Capabilities

- **Layered Hybrid Architecture**: Decoupled `pages/`, `components/` (composition over inheritance), `workflows/` (Facade), `api/` clients, `lifecycle/` ownership, and `reporting/` analytics.
- **API-Driven Test Data & Cleanup**: `TestAccountProvisioner` provisions unique Datafaker accounts via `POST /createAccount` and `CleanupCoordinator` deletes scenario-owned accounts in `@After` regardless of browser failures.
- **Thread-Safe Parallel Execution**: `ThreadLocal<WebDriver>` + `BrowserOptionsFactory` (`ChromeOptions`, `FirefoxOptions`, `EdgeOptions`), PicoContainer `ScenarioContext`, and isolated `RequestSpecification` factories (`1.43x` speedup, `30.01%` time reduction on 2 Chrome workers).
- **Contract & Cross-Layer Validation**: Jackson deserialization (`FAIL_ON_UNKNOWN_PROPERTIES=true`), JSON Schema validation (`schemas/*.json`), and `BigDecimal` monetary assertions (`MonetaryAssertions`, `ProductConsistencyAssertions`, `AccountConsistencyAssertions`).
- **Observability & Quality Gates**: SLF4J/Logback MDC (`scenarioId`, `browser`, `sessionId`), `SanitizedLoggingFilter` + `SensitiveDataMasker`, `FailureClassifier`, `ExecutionHistoryStore`, static HTML `DashboardGenerator`, Spotless, Checkstyle, PMD, CPD, SpotBugs, and OWASP Dependency-Check.

---

## Project Structure

```text
shopflow-automation/
├── .github/workflows/          # PR validation, manual regression, dependency security
├── config/                     # checkstyle.xml, spotbugs-exclude.xml
├── docs/                       # HLD, LLD, API contracts, benchmarks, audit, interview guide
├── scripts/                    # Portable Grid start/stop scripts (ps1 & sh)
├── src/test/java/com/shopflow/
│   ├── api/                    # Clients, specs, filters, request/response models, assertions
│   ├── assertions/crosslayer/  # Account, Product, Monetary cross-layer assertions
│   ├── components/             # Header, Footer, ProductCard, CartModal, Address components
│   ├── config/                 # ConfigReader (System > Env > File), BrowserType, ExecutionMode
│   ├── context/                # PicoContainer ScenarioContext
│   ├── driver/                 # DriverFactory (ThreadLocal), BrowserOptionsFactory, GridHealthChecker
│   ├── hooks/                  # Cucumber lifecycle hooks & evidence capture
│   ├── lifecycle/              # OwnedResource, ResourceRegistry, TestAccountProvisioner, CleanupCoordinator
│   ├── models/                 # Immutable Java 21 records (UserData, AddressData, ProductData, CartItem, PaymentData)
│   ├── pages/                  # BasePage + 11 domain Page Objects
│   ├── reporting/              # FailureClassifier, MetricsCalculator, FlakinessAnalyzer, DashboardGenerator
│   ├── runners/                # TestRunner, SmokeRunner, RegressionRunner
│   ├── steps/                  # UI & Hybrid Cucumber step definitions
│   ├── tests/api/              # Standalone TestNG REST Assured suites
│   ├── utils/                  # WaitUtils, ScreenshotUtil, ExtentManager, SensitiveDataMasker, TestDataFactory
│   └── workflows/              # UI & Hybrid business workflow facades
├── src/test/resources/
│   ├── config/application.properties
│   ├── features/               # @ui and @hybrid Gherkin features
│   ├── schemas/                # JSON Schemas for API contract validation
│   └── suites/api-suite.xml    # Standalone TestNG API suite
├── Jenkinsfile                 # Parameterized Declarative Pipeline
├── docker-compose.yml          # Pinned Selenium Grid 4 Hub + Chrome/Firefox/Edge nodes
└── pom.xml                     # BOM-managed Java 21 build & quality plugins
```

---

## Quick Start

Use `.\mvnw.cmd` on Windows PowerShell or `./mvnw` on Linux/macOS (requires **JDK 21**; Maven `3.9.11` is downloaded automatically by the wrapper).

```bash
# 1. Verify Java 21 & Maven Wrapper
.\mvnw.cmd -version

# 2. Run offline framework unit tests (no browser or internet required)
.\mvnw.cmd test -Dtest="ConfigReaderTest,SensitiveDataMaskerTest,ScreenshotUtilTest,ModelsTest,TestDataFactoryTest,ApiFrameworkUnitTest,HybridLifecycleUnitTest,DriverAndGridUnitTest,ReportingAnalyticsUnitTest"

# 3. Run static analysis & formatting gates
.\mvnw.cmd spotless:apply checkstyle:check pmd:check pmd:cpd-check spotbugs:check

# 4. Run standalone REST Assured API tests (browser-free)
.\mvnw.cmd test -Papi "-Dapi.groups=smoke"
.\mvnw.cmd test -Papi "-Dparallel.threads=2"

# 5. Run UI & Hybrid Cucumber suites (headless Chrome)
.\mvnw.cmd test -Pui -Pci "-Dparallel.threads=2" "-Dcucumber.filter.tags=@ui and @smoke"
.\mvnw.cmd test -Phybrid -Pci "-Dparallel.threads=1" "-Dcucumber.filter.tags=@hybrid and @smoke"
.\mvnw.cmd clean verify -Pui -Pci "-Dparallel.threads=2"
```

### Docker Selenium Grid (Optional)

```bash
# Start Grid Hub + Chrome/Firefox/Edge nodes and wait for /status readiness
.\scripts\grid-start.ps1   # or ./scripts/grid-start.sh on Linux/macOS

# Run tests against Grid
.\mvnw.cmd test -Phybrid -Pci -Dexecution.mode=grid -Dbrowser=chrome "-Dgrid.url=http://localhost:4444"

# Stop project-owned containers
.\scripts\grid-stop.ps1    # or ./scripts/grid-stop.sh
```

---

## Browser Execution Guide

### Configuration Properties & Defaults

Configuration precedence is **JVM System Properties (`-Dkey=value`) > Environment Variables (`SHOPFLOW_KEY` / `KEY`) > `src/test/resources/config/application.properties`**.

| Property | Default (`application.properties` / `pom.xml`) | Supported Values | Notes |
|---|---|---|---|
| `browser` | `chrome` | `chrome`, `firefox`, `edge` | Validated by `BrowserType` enum |
| `headless` | `false` (`true` in `-Pci`) | `true`, `false` | `pom.xml` sets `false`; `-Pci` overrides to `true` |
| `execution.mode` | `local` | `local`, `grid` | `grid` requires a valid `grid.url` |
| `parallel.threads` | `2` | Positive integer | Bound to TestNG `dataproviderthreadcount` (`1` = sequential) |
| `grid.url` | `http://localhost:4444` | HTTP/HTTPS URL | Used when `execution.mode=grid` |
| `browser.width` / `browser.height` | `1440` / `900` | Positive integers | Applied in `BrowserOptionsFactory`; headed mode also maximizes window |
| `explicit.wait` | `15` | Seconds (> 0) | Explicit `WebDriverWait` timeout (`implicitlyWait` is `Duration.ZERO`) |
| `page.load.timeout` / `script.timeout` | `30` / `30` | Seconds (> 0) | WebDriver page-load and async script timeouts |
| `cucumber.tags` | _(empty)_ | Cucumber tag expression | Passed to Surefire as `cucumber.filter.tags` (`-Pui`, `-Phybrid`, `-Psmoke`, `-Pregression`) |
| `report.path` | `target/extent-report.html` | File path | Surefire sets `target/extent-report-${browser}.html` |

### PowerShell Execution Commands

In Windows PowerShell, wrap `-D` properties containing dots or spaces in double quotes (for example `"-Dparallel.threads=1"`).

1. **Chrome headed smoke execution (sequential):**
   ```powershell
   .\mvnw.cmd test "-Dbrowser=chrome" "-Dheadless=false" "-Dexecution.mode=local" "-Dparallel.threads=1" "-Dcucumber.tags=@ui and @smoke"
   ```
2. **Chrome headless smoke execution:**
   ```powershell
   .\mvnw.cmd test -Pui -Pci "-Dparallel.threads=2" "-Dcucumber.tags=@ui and @smoke"
   ```
3. **Complete UI regression:**
   ```powershell
   .\mvnw.cmd test -Pui "-Dbrowser=chrome" "-Dheadless=false" "-Dparallel.threads=2" "-Dcucumber.tags=@ui and @regression"
   ```
4. **Hybrid smoke execution:**
   ```powershell
   .\mvnw.cmd test -Phybrid "-Dbrowser=chrome" "-Dheadless=false" "-Dparallel.threads=1" "-Dcucumber.tags=@hybrid and @smoke"
   ```
5. **Complete hybrid regression:**
   ```powershell
   .\mvnw.cmd test -Phybrid "-Dbrowser=chrome" "-Dheadless=false" "-Dparallel.threads=2" "-Dcucumber.tags=@hybrid and @regression"
   ```
6. **Individual feature execution:**
   ```powershell
   .\mvnw.cmd test "-Dbrowser=chrome" "-Dheadless=false" "-Dparallel.threads=1" "-Dcucumber.features=src/test/resources/features/home/home.feature"
   ```
7. **Individual scenario execution:**
   ```powershell
   .\mvnw.cmd test "-Dbrowser=chrome" "-Dheadless=false" "-Dparallel.threads=1" "-Dcucumber.features=src/test/resources/features/hybrid/hybrid_checkout.feature" "-Dcucumber.filter.name=^Complete a purchase using an API-provisioned customer$"
   ```
8. **Firefox headed execution:**
   ```powershell
   .\mvnw.cmd test "-Dbrowser=firefox" "-Dheadless=false" "-Dexecution.mode=local" "-Dparallel.threads=1" "-Dcucumber.tags=@ui and @smoke"
   ```
9. **Edge headed execution:**
   ```powershell
   .\mvnw.cmd test "-Dbrowser=edge" "-Dheadless=false" "-Dexecution.mode=local" "-Dparallel.threads=1" "-Dcucumber.tags=@ui and @smoke"
   ```
10. **Parallel browser execution:**
    ```powershell
    .\mvnw.cmd test -Pui "-Dbrowser=chrome" "-Dheadless=true" "-Dparallel.threads=2" "-Dcucumber.tags=@ui and @smoke"
    ```
11. **Remote Selenium Grid execution:**
    ```powershell
    .\mvnw.cmd test -Phybrid -Pci "-Dexecution.mode=grid" "-Dbrowser=chrome" "-Dgrid.url=http://localhost:4444" "-Dparallel.threads=2" "-Dcucumber.tags=@hybrid and @smoke"
    ```
12. **API-only execution (no browser launched):**
    ```powershell
    .\mvnw.cmd test -Papi "-Dapi.groups=smoke"
    ```

### Debugging Scenarios in an IDE

- **Run/Debug a single scenario directly:** Install the **Cucumber for Java** plugin (IntelliJ IDEA) or **Cucumber (Gherkin)** extension (VS Code), open any `.feature` file, and click the green gutter icon next to `Scenario:` in **Debug** mode; or create a **TestNG** Run/Debug configuration targeting `com.shopflow.runners.TestRunner` with VM options such as `-Dbrowser=chrome -Dheadless=false -Dcucumber.features=src/test/resources/features/home/home.feature "-Dcucumber.filter.name=^Open homepage$"`.
- **Recommended breakpoints:**
  - **Step definitions** (`src/test/java/com/shopflow/steps/`) to inspect `ScenarioContext` and step arguments.
  - **Workflows** (`src/test/java/com/shopflow/workflows/`) to inspect API provisioning (`TestAccountProvisioner`) and multi-page orchestration.
  - **Page Objects** (`src/test/java/com/shopflow/pages/`) to pause before clicks, waits, or assertions while the headed browser stays open.

### Troubleshooting

- **Browser still runs headless:** Ensure `-Pci` is not active (the `ci` profile sets `<headless>true</headless>`) and pass `"-Dheadless=false"`.
- **PowerShell `-D` flag errors:** Always quote properties containing `.` or spaces, e.g., `"-Dparallel.threads=1"` and `"-Dcucumber.tags=@ui and @smoke"`.
- **Google Vignette ad redirects on `automationexercise.com`:** Clicking navigation links can occasionally trigger `#google_vignette`; `AccountPage` handles this automatically, and `CheckoutPage` in the release branch includes the same guard.
- **Driver download failures (Edge/Firefox):** Selenium Manager requires network access to download missing browser drivers; use Chrome (`159.x` verified locally) or Docker Selenium Grid if a local driver endpoint is blocked.

---

## Reports & Diagnostics

- `target/shopflow-dashboard.html` — Static HTML execution & readiness dashboard
- `target/extent-report-<browser>.html` — Browser-isolated Extent Spark report
- `target/cucumber-html-reports/` — Masterthought Cucumber HTML report (after `verify`)
- `target/history/execution-<id>.json` — Versioned JSON execution history
- `target/logs/shopflow-automation.log` — Sanitized Logback logs with `scenarioId`, `browser`, and `sessionId` MDC
- `target/screenshots/` — Failure screenshots attached to Cucumber & Extent reports

---

## Documentation

- **Architecture**: [High-Level Design](docs/high-level-design.md) | [Low-Level Design](docs/low-level-design.md) | [Architecture & ADRs](docs/architecture.md)
- **Testing & Coverage**: [Test Strategy](docs/test-strategy.md) | [Test Coverage](docs/test-coverage.md) | [API Contracts](docs/api-contracts.md) | [Hybrid Capability Matrix](docs/hybrid-capability-matrix.md)
- **Execution & Grid**: [Selenium Grid](docs/selenium-grid.md) | [Parallel Execution](docs/parallel-execution.md) | [Browser Compatibility](docs/browser-compatibility.md) | [Execution Benchmark](docs/execution-benchmark.md)
- **CI/CD & Quality**: [CI/CD Architecture](docs/ci-cd-architecture.md) | [Quality Gates](docs/quality-gates.md) | [CI Validation Matrix](docs/ci-validation-matrix.md)
- **Analytics & Audit**: [Reporting Architecture](docs/reporting-architecture.md) | [Failure Classification](docs/failure-classification.md) | [Release Readiness](docs/release-readiness.md) | [Framework Reliability Audit](docs/framework-reliability-audit.md) | [Final Engineering Audit](docs/final-engineering-audit.md)
- **Career & Interview**: [Resume Evidence](docs/resume-evidence.md) | [Interview Guide](docs/interview-guide.md)

---

## Known Limitations

- **Local Environment**: Chrome (`159.0.8154.113`) is verified end-to-end; Edge (`159.0.4402.78`) is blocked locally by Selenium Manager `msedgedriver.azureedge.net` download failure; Firefox and Docker are not installed on the local development host.
- **CI/CD Runtimes**: `Jenkinsfile`, GitHub Actions workflows, OWASP Dependency-Check, and SonarQube configurations are implemented and syntax-checked, with live remote CI execution pending repository push.
- **Public AUT Behavior**: `automationexercise.com/api` returns HTTP `200` with `text/html` Content-Type for all responses (handled explicitly) and may return `503` under high concurrency.
