# High-Level Design (HLD)

## System Boundaries & Layers
ShopFlow Automation is structured into seven decoupled layers targeting `https://automationexercise.com`:
1. **Configuration & Driver Layer** (`config/`, `driver/`): `ConfigReader` (`System > Env > File`), `BrowserOptionsFactory`, `DriverFactory` (`ThreadLocal`), `GridHealthChecker`.
2. **Test Data & Lifecycle Layer** (`utils/`, `lifecycle/`): `TestDataFactory` (Datafaker), `ResourceRegistry`, `TestAccountProvisioner`, `CleanupCoordinator`.
3. **API Client Layer** (`api/`): `RequestSpecFactory`, `SanitizedLoggingFilter`, `BaseApiClient`, domain clients (`ProductApiClient`, `BrandApiClient`, `AuthenticationApiClient`, `AccountApiClient`), `ApiAssertions`.
4. **UI Page & Component Layer** (`pages/`, `components/`): `BasePage`, 11 Page Objects, 5 reusable Components (`Header`, `Footer`, `ProductCard`, `CartModal`, `Address`).
5. **Orchestration Layer** (`workflows/`): UI workflows (`Authentication`, `Registration`, `Shopping`, `Checkout`) and Hybrid workflows (`HybridAuthentication`, `HybridAccount`, `HybridProduct`, `HybridCheckout`).
6. **Execution & BDD Layer** (`context/`, `hooks/`, `steps/`, `runners/`, `tests/api/`): PicoContainer `ScenarioContext`, `Hooks`, TestNG `TestRunner`, `suites/api-suite.xml`.
7. **Reporting & Analytics Layer** (`reporting/`, `utils/ExtentManager`): `ExecutionEventCollector`, `FailureClassifier`, `ExecutionHistoryStore`, `MetricsCalculator`, `FlakinessAnalyzer`, `DashboardGenerator`.

```mermaid
flowchart TB
    Trigger["Maven Wrapper / Jenkins / GitHub Actions"] --> Runner["TestNG / Cucumber TestRunner / api-suite.xml"]
    Runner --> Hooks["Hooks & ApiExtentListener"]
    Hooks --> Lifecycle["TestAccountProvisioner & CleanupCoordinator"]
    Hooks --> Driver["DriverFactory (ThreadLocal) + BrowserOptionsFactory"]
    Runner --> Workflows["UI & Hybrid Workflows"]
    Workflows --> Pages["Page Objects & Components"]
    Workflows --> Api["REST Assured API Clients"]
    Pages --> Driver
    Api --> AUT["automationexercise.com/api"]
    Driver --> AUT_UI["automationexercise.com (Web UI)"]
    Hooks --> Reporting["ExtentManager + ExecutionHistoryStore + DashboardGenerator"]
```
