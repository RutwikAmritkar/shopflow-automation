# CI/CD Validation Matrix

| Capability | Trigger / Command | Status | Evidence / Notes |
|---|---|---|---|
| **Java 21 & Maven Enforcer** | `.\mvnw.cmd test-compile` | **Implemented & Verified** | Enforcer rules passed (`JDK 21.0.2`, `Maven 3.9.11`) |
| **Offline Unit Tests + JaCoCo** | `.\mvnw.cmd test jacoco:report -Dtest="*Test"` | **Implemented & Verified** | 27/27 passed |
| **Checkstyle, PMD, CPD, SpotBugs** | `.\mvnw.cmd checkstyle:check pmd:check pmd:cpd-check spotbugs:check` | **Implemented & Verified** | 0 violations, 0 duplicates, 0 SpotBugs |
| **API Smoke Suite** | `.\mvnw.cmd test -Papi "-Dapi.groups=smoke"` | **Implemented & Verified** | Browser-free REST Assured execution |
| **UI & Hybrid Smoke Suites** | `.\mvnw.cmd test -Phybrid -Pci "-Dcucumber.filter.tags=@hybrid and @smoke"` | **Implemented & Verified** | Verified in Chrome headless |
| **OWASP Dependency-Check** | `.\mvnw.cmd dependency-check:check` | **Implemented (Not Run Locally)** | Configured in `pom.xml` (`CVSS >= 7`); NVD download skipped locally |
| **Jenkins Pipeline (`Jenkinsfile`)** | Jenkins Declarative Pipeline | **Implemented (Unverified Runtime)** | Jenkins service running locally; no SCM remote/job configured |
| **GitHub Actions Workflows** | `.github/workflows/*.yml` | **Implemented (Unverified Runtime)** | No GitHub remote configured yet |
| **SonarQube Analysis** | `sonar:sonar` (`RUN_SONAR_ANALYSIS=true`) | **Optional / Blocked** | No SonarQube server available locally |
