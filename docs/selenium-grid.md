# Selenium Grid 4 & Docker Infrastructure

## Hub-and-Node Topology (`docker-compose.yml`)

- **Selenium Hub** (`selenium/hub:4.27.0-20241204`, bound to `127.0.0.1:4444:4444`) combines the Router, Distributor, New Session Queue, Session Map, and Event Bus.
- **Browser Nodes** (`selenium/node-chrome:4.27.0-20241204`, `selenium/node-firefox:4.27.0-20241204`, `selenium/node-edge:4.27.0-20241204`) connect over the Docker Compose network via `SE_EVENT_BUS_HOST=selenium-hub`, with `shm_size: 2gb`, `SE_NODE_MAX_SESSIONS=2`, no privileged mode, and no Docker socket mounts.

```mermaid
flowchart LR
    Runner["Maven / TestNG Worker"] -->|RemoteWebDriver + LocalFileDetector| Hub["Selenium Hub (127.0.0.1:4444)"]
    Hub -->|Route by BrowserType| ChromeNode["node-chrome (max 2 sessions)"]
    Hub -->|Route by BrowserType| FirefoxNode["node-firefox (max 2 sessions)"]
    Hub -->|Route by BrowserType| EdgeNode["node-edge (max 2 sessions)"]
```

## Management & Health Checks

- Start & poll `/status`: `./scripts/grid-start.sh` (Linux/macOS) or `.\scripts\grid-start.ps1` (Windows)
- Stop project containers: `./scripts/grid-stop.sh` or `.\scripts\grid-stop.ps1`
- Programmatic readiness check: `GridHealthChecker.checkStatus(gridUrl)` parses `value.ready` and `value.nodes[].slots[].stereotype.browserName`.

## Local Environment Status

Docker / Docker Compose is **not installed** on the current Windows 10 host, so live Docker container startup and remote Grid execution remain **unverified at runtime** on this machine (`docker-compose.yml`, `GridHealthChecker`, and `RemoteWebDriver` + `LocalFileDetector` are implemented and unit-tested).
