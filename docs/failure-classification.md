# Failure Classification & Root Cause Analysis

## Automated Classification Rules (`FailureClassifier`)

`FailureClassifier` inspects the unwrapped exception cause chain and structured error context:
- `NETWORK_FAILURE`: `ConnectException`, `SocketTimeoutException`, `UnknownHostException`
- `BROWSER_STARTUP_FAILURE`: `NoSuchDriverException`, `SessionNotCreatedException`
- `GRID_INFRASTRUCTURE_FAILURE`: `GRID_UNAVAILABLE` or Grid readiness errors
- `UI_SYNCHRONIZATION_FAILURE`: Selenium `TimeoutException`
- `UI_LOCATOR_FAILURE`: Selenium `NoSuchElementException`
- `API_CONTRACT_FAILURE`: JSON Schema validation mismatch
- `API_TRANSPORT_FAILURE`: Unexpected HTTP transport status
- `BUSINESS_ASSERTION_FAILURE`: `AssertionError`
- `CONFIGURATION_FAILURE`: `IllegalArgumentException`, `IllegalStateException`
- `UNKNOWN_FAILURE`: Fallback when evidence is insufficient

```mermaid
flowchart TD
    Ex["Throwable"] --> Net{"Network Exception?"}
    Net -->|Yes| NF["NETWORK_FAILURE (High)"]
    Net -->|No| Drv{"Driver/Session Init?"}
    Drv -->|Yes| BSF["BROWSER_STARTUP_FAILURE (High)"]
    Drv -->|No| Wait{"Timeout / NoSuchElement?"}
    Wait -->|Yes| UIF["UI_SYNCHRONIZATION / UI_LOCATOR (High)"]
    Wait -->|No| Api{"Schema / HTTP Status?"}
    Api -->|Yes| APF["API_CONTRACT / API_TRANSPORT (High)"]
    Api -->|No| Assert{"AssertionError?"}
    Assert -->|Yes| BAF["BUSINESS_ASSERTION_FAILURE (High)"]
    Assert -->|No| Unk["UNKNOWN_FAILURE / CONFIGURATION"]
```

## Observed RCA Example (Phase 6 Edge Run)
- **Symptom**: `NoSuchDriver: Unable to obtain: msedgedriver` when running `-Dbrowser=edge`.
- **Classification**: `BROWSER_STARTUP_FAILURE` (`High` confidence).
- **Root Cause**: Selenium Manager 4.27.0 attempted to reach `msedgedriver.azureedge.net`, which failed to resolve/respond for Edge `159.0.4402.78`.
- **Action**: Preserved failure without falling back to Chrome; documented Edge local driver block in `docs/browser-compatibility.md`.
