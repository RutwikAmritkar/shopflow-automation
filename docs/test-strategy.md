# ShopFlow Automation — Test Strategy & Coverage Matrix

## Test Pyramid & Execution Profiles

| Layer | Runner / Profile | Command | Browser Required | Parallelism |
|---|---|---|---|---|
| **Unit / Framework** | Surefire (`*Test.java`) | `.\mvnw.cmd test -Dtest="*Test"` | No | Single |
| **API Smoke** | TestNG (`-Papi`) | `.\mvnw.cmd test -Papi "-Dapi.groups=smoke"` | No | `api.threads` (2) |
| **API Regression** | TestNG (`-Papi`) | `.\mvnw.cmd test -Papi "-Dparallel.threads=2"` | No | `parallel.threads` (2) |
| **UI Smoke** | Cucumber (`-Psmoke`) | `.\mvnw.cmd test -Psmoke -Pci "-Dparallel.threads=2"` | Yes (Headless/Grid) | `parallel.threads` (2) |
| **UI Regression** | Cucumber (`-Pci`) | `.\mvnw.cmd clean verify -Pci "-Dparallel.threads=2"` | Yes (Headless/Grid) | `parallel.threads` (2) |
| **Static Analysis** | Spotless/Checkstyle/PMD/CPD | `.\mvnw.cmd checkstyle:check pmd:check pmd:cpd-check` | No | — |

## API Test Coverage Matrix (24 Executable TestNG Invocations)

| Module | Test Class | Endpoint(s) | Groups | Techniques |
|---|---|---|---|---|
| **Products** | `ProductApiTest` | `GET /productsList`, `POST /productsList`, `POST /searchProduct` | `api`, `smoke`, `regression`, `positive`, `negative`, `contract`, `products` | Contract/Schema, Data-Driven (`@DataProvider`), Equivalence Partitioning |
| **Brands** | `BrandApiTest` | `GET /brandsList`, `PUT /brandsList` | `api`, `smoke`, `regression`, `positive`, `negative`, `contract`, `brands` | Contract/Schema, Collection Invariants, Negative Method |
| **Authentication** | `AuthenticationApiTest` | `POST /verifyLogin`, `DELETE /verifyLogin` | `api`, `smoke`, `regression`, `positive`, `negative`, `contract`, `authentication` | Decision Table (`@DataProvider`), Owned Account Provisioning |
| **Accounts** | `AccountApiTest` | `POST /createAccount`, `GET /getUserDetailByEmail`, `PUT /updateAccount`, `DELETE /deleteAccount` | `api`, `smoke`, `regression`, `positive`, `negative`, `contract`, `accounts`, `e2e` | State Transition (Create → Retrieve → Login → Update → Delete → 404), Negative Validation |
