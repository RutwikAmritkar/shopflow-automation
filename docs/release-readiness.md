# Automation Release Readiness Policy

## Assessment States
- **PASS**: All mandatory quality gates pass, 0 critical/business scenario failures, >0 executed tests, and 0 unresolved cleanup failures.
- **FAIL**: Any mandatory quality gate fails, any critical scenario fails, 0 tests executed, or unresolved critical cleanup failure occurs.
- **REVIEW_REQUIRED**: Non-critical failures, `SUSPECTED_FLAKY` scenarios, or optional security/cross-browser checks blocked.
- **INSUFFICIENT_EVIDENCE**: Required suites were not executed or `FlakinessAnalyzer` reports `INSUFFICIENT_HISTORY` (<5 comparable runs).

## Flaky Test & Quarantine Policy (`FlakinessAnalyzer`)
- Requires at least `MIN_COMPARABLE_RUNS = 5` runs with matching `stableId` and `browser`.
- Infrastructure outages (`NETWORK_FAILURE`, `GRID_INFRASTRUCTURE_FAILURE`, `BROWSER_STARTUP_FAILURE`) are classified as `INFRASTRUCTURE_AFFECTED` rather than `SUSPECTED_FLAKY`.
- Blanket TestNG retries are disabled; failed business assertions always fail the build.
