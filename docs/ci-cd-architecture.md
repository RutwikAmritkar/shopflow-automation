# CI/CD Architecture (Jenkins + GitHub Actions)

## Design Overview
- **Primary CI/CD**: [Jenkinsfile](../Jenkinsfile) (Declarative Pipeline as Code) supporting parameterized `TEST_LAYER` (`UI`, `API`, `HYBRID`, `ALL`), `TEST_SUITE` (`SMOKE`, `REGRESSION`, `E2E`), `BROWSER`, `EXECUTION_MODE` (`local`, `grid`), `HEADLESS`, `THREAD_COUNT` (`1`–`2`), `RUN_SECURITY_SCAN`, and `RUN_SONAR_ANALYSIS`.
- **Supplementary GitHub Actions**:
  - [pr-validation.yml](../.github/workflows/pr-validation.yml): Fast PR gate (JDK 21, offline unit tests, Cucumber dry-run, Checkstyle, PMD, CPD, SpotBugs) with `contents: read` least-privilege permissions.
  - [manual-regression.yml](../.github/workflows/manual-regression.yml): `workflow_dispatch` runner supporting `ui`/`api`/`hybrid` and `local`/`grid` with guaranteed Grid teardown (`if: always()`).
  - [dependency-security.yml](../.github/workflows/dependency-security.yml): Weekly + manual OWASP Dependency-Check scan.

```mermaid
flowchart TD
    PR["Pull Request / Push"] --> GHA["GitHub Actions: pr-validation.yml"]
    GHA --> Gates["Unit Tests + Dry-Run + Checkstyle + PMD + CPD + SpotBugs"]
    Manual["Jenkins Parameterized Build"] --> Validate["Validate Params & Env"]
    Validate --> Quality["Unit Tests + Static Analysis + Optional OWASP/Sonar"]
    Quality -->|EXECUTION_MODE=grid & LAYER!=API| Grid["Start Docker Grid + Poll /status"]
    Quality -->|EXECUTION_MODE=local or LAYER=API| Exec["Run Maven Profile (-Pui / -Papi / -Phybrid)"]
    Grid --> Exec
    Exec --> Post["Archive Reports/Logs/Screenshots + Stop Grid + ci-build-summary.json"]
```
