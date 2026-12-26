# ShopFlow Automation — Test Coverage Summary

## Executable Suite Counts

| Execution Layer | Profile / Command | Executable Tests |
|---|---|---|
| **Offline Unit & Framework** | `.\mvnw.cmd test -Dtest="*Test"` | **33** (across 9 unit test classes) |
| **Standalone REST Assured API** | `.\mvnw.cmd test -Papi "-Dparallel.threads=2"` | **24** invocations (across 18 methods in 4 API classes; 4 `@smoke`) |
| **Pure UI BDD (`@ui`)** | `.\mvnw.cmd test -Pui -Pci` | **14** scenarios (across 6 feature files; 7 `@smoke`) + 33 unit tests |
| **Hybrid UI/API BDD (`@hybrid`)** | `.\mvnw.cmd test -Phybrid -Pci` | **8** scenarios (across 4 feature files; 2 `@smoke`) + 33 unit tests |

## Hybrid Scenarios (`@hybrid`)

| ID | Feature | Scenario | Tags | Setup | Cleanup |
|---|---|---|---|---|---|
| H-01 | `hybrid_authentication.feature` | Authenticate through the UI using an API-provisioned customer | `@hybrid @smoke @regression @authentication @positive` | API (`createAccount`) | API (`deleteAccount`) |
| H-02 | `hybrid_authentication.feature` | Reject authentication after account deletion through the API | `@hybrid @regression @authentication @negative` | API (`createAccount` -> `deleteAccount`) | API (idempotent `404`) |
| H-03 | `hybrid_account_lifecycle.feature` | Verify a customer registered through the UI using the account API | `@hybrid @regression @registration @positive` | UI Registration | API (`deleteAccount`) |
| H-04 | `hybrid_account_lifecycle.feature` | Verify updated customer information in the web application | `@hybrid @regression @account @positive` | API (`createAccount` -> `updateAccount`) | API (`deleteAccount`) |
| H-05 | `hybrid_account_lifecycle.feature` | Verify UI account deletion through the account API | `@hybrid @regression @account @positive` | API (`createAccount`) | UI Deletion + API `404` verify |
| H-06 | `hybrid_product_consistency.feature` | Verify product information consistency between API and UI | `@hybrid @regression @products @positive` | API (`productsList`) | N/A |
| H-07 | `hybrid_product_consistency.feature` | Verify supported product search consistency across UI and API | `@hybrid @regression @products @positive` | API (`searchProduct`) | N/A |
| H-08 | `hybrid_checkout.feature` | Complete a purchase using an API-provisioned customer | `@hybrid @e2e @smoke @regression @checkout @positive` | API (`createAccount` + `productsList`) | API (`deleteAccount`) |
