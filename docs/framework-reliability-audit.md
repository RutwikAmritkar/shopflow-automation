# Framework Reliability Audit

| Finding ID | Affected File / Scenario | Description | Severity | Supporting Evidence | Remediation & Status |
|---|---|---|---|---|---|
| **REL-01** | `ProductsPage.addFirstProductToCart()` | Unverified `.product .add-to-cart` locator silently no-oped | High | Phase 1 run failed with `0` items in cart | **Fixed (Phase 2)**: `ProductCardComponent` + `CartModalComponent` + explicit waits |
| **REL-02** | `AccountPage.clickContinue()` | `#google_vignette` ad redirect blocked header navigation | Medium | Phase 3 run timed out waiting for `/logout` | **Fixed (Phase 3)**: Explicit `google_vignette` URL check navigating to `/` |
| **REL-03** | `ProductApiClient.getAllProducts()` | Public AUT intermittently returned HTTP `503` | Medium | Phase 5 parallel run failed on `GET /productsList` | **Fixed (Phase 5)**: Bounded single retry on read-only `GET /productsList` |
| **REL-04** | `ScreenshotUtil.saveScreenshot()` | Potential NPE on `target.getParent()` | Low | SpotBugs `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` | **Fixed (Phase 7)**: Explicit null guard before `Files.createDirectories` |
| **REL-05** | `POST /createAccount` | Public AUT rate-limits concurrent account creation with `503` | Medium | Observed in Phase 5 `parallel.threads=2` run | **Open Limitation**: Non-idempotent `POST` is not retried; run with conservative concurrency |
| **REL-06** | `hybrid_product_consistency.feature` | UI card concatenates `"Sleeved Tops"` onto `"Sleeves Printed Top - White"` | Low | Observed in Phase 5 search parity run | **Open AUT Defect**: Documented in `hybrid-capability-matrix.md`; prefix-aware assertion |
| **REL-07** | `ExtentManager` / `Hooks` | Lacked structured failure classification, execution history, and HTML dashboard | Medium | Phase 7 audit | **Fixed (Phase 8)**: `ExecutionEventCollector`, `FailureClassifier`, `ExecutionHistoryStore`, `DashboardGenerator` |
