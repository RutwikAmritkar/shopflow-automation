# ShopFlow API Contracts (`automationexercise.com/api`)

Observed contract behavior from controlled live discovery against `https://automationexercise.com/api`:

1. **Transport vs. Application Status**: All tested endpoints return **HTTP 200** at the transport layer, even when the documented status is `400`, `404`, or `405`. The actual outcome is conveyed in the JSON body via `"responseCode"` (`200`, `201`, `400`, `404`, `405`) and `"message"`.
2. **Content-Type Discrepancy**: Responses return `Content-Type: text/html; charset=utf-8` even though the payload is valid JSON. Framework deserialization and schema validation parse `response.asString()` explicitly rather than assuming `application/json`.
3. **Request Format**: Write/search/auth endpoints accept `application/x-www-form-urlencoded` form parameters (not JSON bodies).

| Endpoint Name | Path | HTTP Method | Request Content-Type | Required Parameters | Optional Parameters | Documented Status | Observed HTTP | Observed `responseCode` |
|---|---|---|---|---|---|---|---|---|
| Get All Products | `/productsList` | `GET` | None | — | — | 200 | 200 | 200 |
| Post All Products (Negative) | `/productsList` | `POST` | `application/x-www-form-urlencoded` | — | — | 405 | 200 | 405 |
| Get All Brands | `/brandsList` | `GET` | None | — | — | 200 | 200 | 200 |
| Put All Brands (Negative) | `/brandsList` | `PUT` | `application/x-www-form-urlencoded` | — | — | 405 | 200 | 405 |
| Search Product | `/searchProduct` | `POST` | `application/x-www-form-urlencoded` | `search_product` | — | 200 / 400 | 200 | 200 / 400 |
| Verify Login | `/verifyLogin` | `POST` | `application/x-www-form-urlencoded` | `email`, `password` | — | 200 / 400 / 404 | 200 | 200 / 400 / 404 |
| Delete Verify Login (Negative) | `/verifyLogin` | `DELETE` | None | — | — | 405 | 200 | 405 |
| Create User Account | `/createAccount` | `POST` | `application/x-www-form-urlencoded` | `name`, `email`, `password`, `firstname`, `lastname`, `address1`, `country`, `zipcode`, `state`, `city`, `mobile_number` | `title`, `birth_date`, `birth_month`, `birth_year`, `company`, `address2` | 201 / 400 | 200 | 201 / 400 |
| Update User Account | `/updateAccount` | `PUT` | `application/x-www-form-urlencoded` | `email`, `password`, `name`, `firstname`, `lastname`, `address1`, `country`, `zipcode`, `state`, `city`, `mobile_number` | `title`, `birth_date`, `birth_month`, `birth_year`, `company`, `address2` | 200 / 400 / 404 | 200 | 200 / 400 / 404 |
| Get User Detail by Email | `/getUserDetailByEmail` | `GET` | Query param | `email` | — | 200 / 400 / 404 | 200 | 200 / 400 / 404 |
| Delete User Account | `/deleteAccount` | `DELETE` | `application/x-www-form-urlencoded` | `email`, `password` | — | 200 / 400 / 404 | 200 | 200 / 400 / 404 |
