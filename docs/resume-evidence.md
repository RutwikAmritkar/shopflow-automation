# ShopFlow Automation — Resume Evidence & Portfolio Presentation

**Classification:** Personal Flagship Portfolio Project (`https://github.com/RutwikAmritkar/shopflow-automation`)

## ATS-Optimized Resume Project Section

**ShopFlow — Hybrid UI & API Test Automation Framework** *(Personal Project)* | [GitHub](https://github.com/RutwikAmritkar/shopflow-automation)
*Java 21, Selenium WebDriver 4, Cucumber 7 BDD, TestNG, REST Assured, Jackson, Maven, Jenkins, Docker Selenium Grid*

- Architected a thread-safe hybrid UI/API test automation framework using Java 21, Selenium 4, Cucumber 7 BDD, TestNG, and REST Assured, enforcing SOLID/DRY boundaries across 11 Page Objects, 5 reusable UI Components, and 4 Business Workflow facades.
- Engineered API-driven test data provisioning (`TestAccountProvisioner`) and failure-resilient teardown (`CleanupCoordinator`) with `ThreadLocal` resource tracking, reducing account setup from ~6–10s (UI) to ~150–1,250 ms (API) and guaranteeing cleanup independent of browser state.
- Implemented REST Assured domain clients (`ProductApiClient`, `BrandApiClient`, `AuthenticationApiClient`, `AccountApiClient`) with isolated `RequestSpecification` factories, Jackson strict deserialization, JSON Schema validation, and independent HTTP vs. application `responseCode` assertions across 24 API test invocations.
- Configured parallel scenario execution (`@DataProvider(parallel = true)` + `ThreadLocal<WebDriver>`), achieving a **1.43x speedup (30.01% time reduction)** on 2 Chrome workers, alongside Docker Compose Selenium Grid 4 (`GridHealthChecker`) and `RemoteWebDriver` `LocalFileDetector` support.
- Integrated automated quality gates (Checkstyle, PMD, CPD, SpotBugs, OWASP Dependency-Check) into a parameterized `Jenkinsfile` and GitHub Actions workflows, paired with a deterministic `FailureClassifier`, atomic JSON history (`ExecutionHistoryStore`), and static HTML `DashboardGenerator`.

## LinkedIn Featured Project Summary

Built **ShopFlow**, a Java 21 hybrid test automation framework combining Selenium WebDriver 4, Cucumber 7 BDD, TestNG, and REST Assured for end-to-end e-commerce workflows. Highlights include API-driven dynamic test data provisioning (Datafaker), automated cross-layer UI/API parity checks (`BigDecimal` monetary assertions), `ThreadLocal` parallel execution (30.01% faster on 2 Chrome workers), Dockerized Selenium Grid 4, Jenkins Declarative Pipeline + GitHub Actions CI, static analysis gates (Checkstyle, PMD, CPD, SpotBugs), and an execution analytics dashboard with deterministic failure classification.

## GitHub About & Topics Recommendations

- **Description**: `Enterprise-style hybrid UI and API test automation framework using Java 21, Selenium 4, Cucumber BDD, TestNG, REST Assured, Jenkins, and Docker Selenium Grid.`
- **Topics**: `java`, `selenium`, `selenium-webdriver`, `cucumber`, `cucumber-bdd`, `testng`, `rest-assured`, `test-automation`, `sdet`, `api-testing`, `hybrid-testing`, `jenkins`, `docker`, `selenium-grid`, `maven`, `page-object-model`, `github-actions`

## Verified Source-to-Claim Mapping

| Claim | Supporting Classes / Files | Execution Evidence |
|---|---|---|
| **Java 21 + Quality Gates** | `pom.xml`, `config/checkstyle.xml`, `config/spotbugs-exclude.xml` | `spotless:apply checkstyle:check pmd:check pmd:cpd-check spotbugs:check` (0 errors across 111 files) |
| **Parallel `ThreadLocal` Driver** | `DriverFactory`, `BrowserOptionsFactory`, `DriverAndGridUnitTest` | `.\mvnw.cmd test -Pui -Pci -Dbrowser=chrome "-Dparallel.threads=2"` (34/34 passed, 61.29s vs 87.57s) |
| **REST Assured & Schema Validation** | `BaseApiClient`, `*ApiClient`, `ApiAssertions`, `schemas/*.json` | `.\mvnw.cmd test -Papi "-Dparallel.threads=2"` (24/24 passed, 0 WebDriver) |
| **Hybrid Provisioning & Cleanup** | `TestAccountProvisioner`, `CleanupCoordinator`, `HybridSteps` | `.\mvnw.cmd test -Phybrid -Pci "-Dparallel.threads=1"` (8/8 hybrid scenarios + 33/33 unit tests = 41/41) |
| **Failure Classification & Dashboard** | `FailureClassifier`, `ExecutionHistoryStore`, `DashboardGenerator` | `ReportingAnalyticsUnitTest` + `target/shopflow-dashboard.html` |
