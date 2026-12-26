# Browser Compatibility Matrix

| Browser | Local Binary Detected | Local Execution (`@ui and @smoke`) | Grid Execution | Notes |
|---|---|---|---|---|
| **Chrome** | `159.0.8154.113` | **34/34 Passed** (27 unit + 7 smoke) | Unverified (Docker unavailable) | Primary browser; headless & parallel verified |
| **Edge** | `159.0.4402.78` | **Blocked (`NoSuchDriver`)** | Unverified (Docker unavailable) | Selenium Manager 4.27.0 failed to download `msedgedriver` from `msedgedriver.azureedge.net` |
| **Firefox** | Not installed | Blocked locally | Unverified (Docker unavailable) | `FirefoxOptions` + `FirefoxProfile` verified in `DriverAndGridUnitTest` |
