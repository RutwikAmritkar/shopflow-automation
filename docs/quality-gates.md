# ShopFlow Automated Quality Gates Policy

| Gate | Command / Plugin | Pass Condition | Blocks Build | Report Location |
|---|---|---|---|---|
| **Java 21 & Maven Enforcer** | `maven-enforcer-plugin:3.5.0` | JDK 21, Maven 3.9+, no duplicate POM deps | Yes | Console |
| **Offline Framework Unit Tests** | `.\mvnw.cmd test -Dtest="*Test"` | 100% pass (27/27), 0 skipped | Yes | `target/surefire-reports/` |
| **Cucumber Dry-Run** | `.\mvnw.cmd test -Dtest=TestRunner -Dcucumber.execution.dry-run=true` | 100% steps mapped (22/22) | Yes | Console |
| **Checkstyle** | `maven-checkstyle-plugin:3.6.0` | 0 violations (`config/checkstyle.xml`) | Yes | Console |
| **PMD & CPD** | `maven-pmd-plugin:3.26.0` | 0 violations, 0 duplicate token blocks (>=50) | Yes | `target/pmd.xml`, `target/cpd.xml` |
| **SpotBugs** | `spotbugs-maven-plugin:4.8.6.6` | 0 bugs (`config/spotbugs-exclude.xml`) | Yes | `target/spotbugsXml.xml` |
| **OWASP Dependency-Check** | `dependency-check-maven:11.1.1` | No CVSS >= 7.0 vulnerabilities | Yes (when enabled) | `target/dependency-check-report.*` |
| **SonarQube** | `sonar:sonar` (optional) | Quality Gate OK | Optional (disabled if no server) | SonarQube server |

```mermaid
flowchart LR
    Commit["PR / Push / Jenkins Trigger"] --> Unit["Offline Unit Tests + Dry-Run"]
    Unit --> Static["Checkstyle + PMD + CPD + SpotBugs"]
    Static --> Security["OWASP Dependency-Check (opt-in/weekly)"]
    Security --> Suite["UI / API / Hybrid Suite"]
    Suite --> Reports["Extent + Cucumber HTML + Surefire XML"]
```
