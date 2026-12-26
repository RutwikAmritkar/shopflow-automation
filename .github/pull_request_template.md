## Change Summary
- Describe what changed and why.

## Affected Modules
- [ ] `config/` / `driver/` / `lifecycle/`
- [ ] `pages/` / `components/` / `workflows/`
- [ ] `api/` (clients, models, schemas)
- [ ] `features/` / `steps/`
- [ ] `ci/` / `Jenkinsfile` / `.github/workflows/`

## Verification Checklist
- [ ] Offline unit tests pass (`./mvnw test -Dtest="*Test"`)
- [ ] Cucumber dry-run passes (`./mvnw test -Dtest=TestRunner -Dcucumber.execution.dry-run=true`)
- [ ] Static analysis passes (`./mvnw checkstyle:check pmd:check pmd:cpd-check spotbugs:check`)
- [ ] No hardcoded credentials, secrets, or `Thread.sleep`
- [ ] Resource cleanup & parallel safety verified
