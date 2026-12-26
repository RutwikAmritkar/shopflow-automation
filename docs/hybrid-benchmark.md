# ShopFlow Hybrid Execution Benchmark

## Methodology

Comparison of equivalent End-to-End Checkout flows under identical conditions (Chrome headless, local execution, `https://automationexercise.com`):
- **Baseline (Pure UI — `checkout.feature`)**: UI registration (`/login` -> `/signup`) + UI shopping & checkout + UI account deletion (`/delete_account`).
- **Optimized (Hybrid API/UI — `hybrid_checkout.feature`)**: API account provisioning (`POST /createAccount` + `GET /getUserDetailByEmail`) + UI login, shopping & checkout + API account cleanup (`DELETE /deleteAccount`).

## Measured Observations

| Phase | Baseline (Pure UI) | Optimized (Hybrid API/UI) | Notes |
|---|---|---|---|
| **Account Setup** | ~6–10s (browser form fill + DOM navigation) | **~150–1,250 ms** (`TestAccountProvisioner`) | Observed `durationMs=432`–`1250` in `target/logs/shopflow-automation.log` |
| **Account Cleanup** | ~2–4s (UI click `/delete_account` + banner wait) | **~550–1,008 ms** (`CleanupCoordinator`) | Observed `durationMs=1008` in `Hooks` cleanup summary |
| **UI Business Execution** | Checkout + Payment | Login + Checkout + Payment | Same browser verification scope |

## Engineering Note
Because `automationexercise.com` is a shared public demo site subject to variable network latency and occasional `503` rate limiting under high concurrency, exact total wall-clock percentages vary across runs. The primary architectural benefit of API-driven setup/cleanup is **eliminating ~8–12s of brittle UI form-filling per test** and **guaranteeing WebDriver-independent cleanup even after browser crashes**.
