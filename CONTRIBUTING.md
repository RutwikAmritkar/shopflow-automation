# Contributing to ShopFlow Automation

1. Branch from `main` using a descriptive prefix (`feat/`, `fix/`, `docs/`).
2. Run offline unit tests and static analysis before opening a pull request:
   ```bash
   .\mvnw.cmd spotless:apply checkstyle:check pmd:check pmd:cpd-check spotbugs:check
   .\mvnw.cmd test -Dtest="ConfigReaderTest,SensitiveDataMaskerTest,ScreenshotUtilTest,ModelsTest,TestDataFactoryTest,ApiFrameworkUnitTest,HybridLifecycleUnitTest,DriverAndGridUnitTest,ReportingAnalyticsUnitTest"
   ```
3. Never commit credentials, `.env` files, `target/` artifacts, or `Thread.sleep` calls.
4. Keep `@ui`, `@hybrid`, and `-Papi` execution boundaries clean.
