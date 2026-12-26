# ShopFlow Hybrid Capability Matrix (`automationexercise.com`)

| Business Operation | UI Availability | API Availability | Cross-Layer Validation | Test Data Provisioning | API Cleanup | Known Limitations |
|---|---|---|---|---|---|---|
| **Account Creation** | Yes (`/login` -> `/signup`) | Yes (`POST /createAccount`) | Yes (UI register -> API `getUserDetailByEmail`) | Yes (primary setup mechanism) | Yes (`DELETE /deleteAccount`) | API returns HTTP 200 with `responseCode: 201` |
| **Account Retrieval** | Partial (Checkout addresses, header name) | Yes (`GET /getUserDetailByEmail`) | Yes (API profile vs. UI checkout/header) | N/A | N/A | No dedicated UI profile edit page; password not returned |
| **Account Update** | No dedicated UI profile edit page | Yes (`PUT /updateAccount`) | Yes (API update -> UI checkout/header) | N/A | Yes | Requires full account form payload (`PUT`) |
| **Account Deletion** | Yes (`Header` -> `/delete_account`) | Yes (`DELETE /deleteAccount`) | Yes (UI delete -> API 404; API delete -> UI login reject) | N/A | Yes | Non-idempotent (`404` on second delete) |
| **Credential Verification** | Yes (`POST /login`) | Yes (`POST /verifyLogin`) | Yes (API verify -> UI login; UI register -> API verify) | Yes | N/A | No JWT/OAuth2; cookie-based UI session only |
| **Product Listing** | Yes (`/products`, `/product_details/{id}`) | Yes (`GET /productsList`) | Yes (name, price `BigDecimal`, brand, category) | Yes | N/A | No product creation API |
| **Product Search** | Yes (`/products?search=...`) | Yes (`POST /searchProduct`) | Yes (matching product names/IDs across layers) | N/A | N/A | Ordering not guaranteed; `text/html` Content-Type; UI card concatenates `"Sleeved Tops"` onto `"Sleeves Printed Top - White"` |
| **Cart & Checkout** | Yes (`/view_cart`, `/checkout`, `/payment`) | **No** (UI-only) | Partial (API user/product vs. UI checkout & totals) | Via API user + API product | Via API user delete | No cart, checkout, order, or payment APIs |
