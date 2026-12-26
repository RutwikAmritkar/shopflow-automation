# Security Policy

## Supported Scope
ShopFlow Automation is a personal test automation portfolio framework targeting the public demo application `https://automationexercise.com` using synthetic test data only.

## Security Controls
- Credentials, tokens, and payment fields are masked by `SensitiveDataMasker`, `SanitizedLoggingFilter`, `UserData.toString()`, and `PaymentData.toString()`.
- OWASP Dependency-Check (`dependency-check-maven`) is configured with `failBuildOnCVSS=7`.
- Selenium Grid (`docker-compose.yml`) binds strictly to `127.0.0.1` without privileged containers or Docker socket mounts.

## Reporting a Vulnerability
If you discover a security issue in this repository, please open a private security advisory on GitHub rather than posting sensitive details in public issues.
