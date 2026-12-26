# ShopFlow Automation — Architecture & Design Decisions

## Layered Hybrid Architecture

```text
src/test/java/com/shopflow/
├── config/         # ConfigReader (System > Env > File), BrowserType, ExecutionMode
├── driver/         # ThreadLocal DriverFactory (Chrome/Firefox/Edge, Local/Grid)
├── context/        # PicoContainer ScenarioContext
├── hooks/          # Cucumber @Before/@After/@AfterAll (skip browser for @api-only)
├── models/         # Immutable Java 21 records (UserData, AddressData, ProductData, CartItem, PaymentData)
├── pages/          # Page Object Model (BasePage + 11 domain pages)
├── components/     # Composition-based UI components (Header, Footer, ProductCard, CartModal, Address)
├── workflows/      # Facade business workflows (Auth, Registration, Shopping, Checkout)
├── steps/          # Thin Cucumber step definitions
├── runners/        # TestRunner, SmokeRunner, RegressionRunner
├── api/            # REST Assured API layer (clients, specs, filters, models, assertions, lifecycle, reporting)
└── utils/          # WaitUtils, ScreenshotUtil, ExtentManager, SensitiveDataMasker, TestDataFactory
```

## Architecture Decision Records (ADRs)

| Decision | Context | Selected Approach & Implementing Classes | Trade-offs |
|---|---|---|---|
| **REST Assured + Jackson** | Needed typed API automation alongside Selenium | `BaseApiClient` + `ObjectMapper` (`FAIL_ON_UNKNOWN_PROPERTIES=true`) | Requires explicit `response.asString()` parsing because server returns `text/html` Content-Type |
| **Isolated Request Specs** | Concurrent API tests must not mutate global state | `RequestSpecFactory` creates fresh `RequestSpecification` per call | Slightly more object allocation per request, eliminates race conditions |
| **Separate Transport vs. App Codes** | `automationexercise.com/api` returns HTTP 200 for 400/404/405 errors | `ApiAssertions` checks `httpStatus` and JSON `responseCode` independently | Prevents false passes on `HTTP 200` error envelopes |
| **TestNG for API, Cucumber for UI** | Standalone API tests don't need Gherkin overhead | `suites/api-suite.xml` (`-Papi`) runs TestNG; `TestRunner` runs Cucumber | Keeps API feedback fast (<30s) while reserving BDD for business/hybrid flows |
| **Sanitized Logging Filter** | `log().all()` exposes passwords and credentials | `SanitizedLoggingFilter` + `SensitiveDataMasker` redact sensitive keys | Detailed body logging is opt-in via `api.logging.response=true` |
| **API Lifecycle Service** | Tests must be independent and self-cleaning | `AccountLifecycleService` tracks `ThreadLocal` owned accounts and deletes in `@AfterMethod(alwaysRun=true)` | Extra API calls per test, guarantees zero shared-account pollution |

## Hybrid UI/API Architecture Flow

```mermaid
flowchart LR
    Test["Cucumber Scenario (@hybrid)"] --> HooksBefore["Hooks (@Before): MDC + Extent + DriverFactory"]
    HooksBefore --> Provisioner["TestAccountProvisioner (POST /createAccount)"]
    Provisioner --> Registry["ResourceRegistry (ScenarioContext)"]
    Test --> HybridWF["Hybrid Workflows (Auth / Account / Product / Checkout)"]
    HybridWF --> API["REST Assured Clients"]
    HybridWF --> UI["Selenium Page Objects & Components"]
    API --> Assertions["Cross-Layer Assertions (BigDecimal & Profile Parity)"]
    UI --> Assertions
    Test --> HooksAfter["Hooks (@After): Screenshot -> Quit Driver -> CleanupCoordinator (DELETE /deleteAccount)"]
```

## Resource Ownership Lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING_CREATION
    PENDING_CREATION --> CREATED: HTTP 200 / responseCode 201
    PENDING_CREATION --> CREATION_UNCERTAIN: Network/Timeout Error
    CREATION_UNCERTAIN --> CREATED: GET /getUserDetailByEmail == 200
    CREATION_UNCERTAIN --> CLEANED: GET /getUserDetailByEmail == 404
    CREATED --> CLEANED: DELETE == 200 or 404
    CREATED --> CLEANUP_FAILED: DELETE Exception/Error
```
