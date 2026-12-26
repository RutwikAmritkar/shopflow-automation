# Changelog

## [1.0.0-rc1] - 2026-12-26
### Added
- **Foundation (Phase 1)**: Java 21, Maven Wrapper `3.9.11`, BOM-managed `pom.xml`, `ConfigReader`, Logback MDC logging, `ThreadLocal` `DriverFactory`, strict explicit-wait `BasePage`.
- **Architecture (Phase 2)**: 11 Page Objects, 5 reusable Components, 4 UI Workflow facades, immutable Java 21 records (`UserData`, `AddressData`, `ProductData`, `CartItem`, `PaymentData`).
- **UI Suite (Phase 3)**: 6 Gherkin features (14 `@ui` scenarios) with `Datafaker` `TestDataFactory`.
- **API Suite (Phase 4)**: 4 REST Assured clients, JSON Schema validation, `SanitizedLoggingFilter`, `AccountLifecycleService`, 24 TestNG API test invocations (`-Papi`).
- **Hybrid Suite (Phase 5)**: 4 Hybrid features (8 `@hybrid` scenarios), `TestAccountProvisioner`, `CleanupCoordinator`, cross-layer assertions.
- **Parallel & Grid (Phase 6)**: `BrowserOptionsFactory`, `GridHealthChecker`, `docker-compose.yml`, `1.43x` parallel Chrome speedup.
- **CI/CD & Quality Gates (Phase 7)**: SpotBugs, JaCoCo, OWASP Dependency-Check, enhanced `Jenkinsfile`, GitHub Actions workflows, PR template, Dependabot.
- **Reporting & Analytics (Phase 8)**: `FailureClassifier`, `ExecutionEventCollector`, `ExecutionHistoryStore`, `MetricsCalculator`, `FlakinessAnalyzer`, `DashboardGenerator`.
