# Project audit

Audit date: 2026-11-28. Scope: the project brief and the original QAP requirements subsequently supplied by the student.

The authoritative detailed comparison against the original QAP is [QAP requirements review](QAP_REQUIREMENTS_REVIEW.md). All required API behaviors are implemented and all eleven required Postman feature categories have reviewed data-result screenshots. Docker launchers now generate the initial `.env` automatically; the optional merge-triggered Docker Hub publication has not been completed. Read those findings before describing the submission as fully complete.

| Requirement | Implementation and verification |
| --- | --- |
| Java 21, Spring Boot 3+ | Java 21, Spring Boot 3.5.6; Maven build and executable jar |
| Layered architecture | Controller, service, repository, entity, DTO, mapper, exception and config packages |
| Members and membership enum | All specified fields; MONTHLY, ANNUAL, LIFETIME |
| Tournaments | All specified dates, location and decimal money fields |
| Many-to-many registration | `member_tournaments` join table; registration updates both sides; duplicate returns 409 |
| Member and tournament CRUD | All ten operations exercised through MockMvc with real persistence |
| Six searches | All six required searches exercised after creating and registering records |
| DTOs and builder pattern | No REST entity responses; mapper beans and Lombok DTO builders |
| Validation | Email, required fields, sizes, phone syntax, membership date, date range and decimal constraints |
| Error handling | Structured validation, missing resource, malformed input and conflict responses |
| UI | Thymeleaf home, members, tournaments, registration; valid/invalid forms and rendered views tested |
| OpenAPI | `/v3/api-docs` content tested; `/swagger-ui.html` redirect tested |
| Postman | Importable collection with all 17 operations, saved IDs and success assertions |
| MySQL and migrations | Flyway V1 schema; native MySQL enum matches Hibernate; opt-in MySQL integration test |
| Local and AWS profiles | Environment-based credentials; AWS certificate/hostname verification; deployment steps in README |
| Docker | Multi-stage Java 21 build; non-root runtime; Compose DB health dependency and persistent volume |
| CI/CD | PR/push verification with disposable MySQL; Docker build; report upload; manual main-only Docker publishing |
| Unit and integration tests | Mockito services, MockMvc with JPA/H2, context smoke test, conditional real-MySQL test |
| Coverage | JaCoCo 80% line gate across service/controller code; generated report under `target/site/jacoco` |
| Documentation | README, architecture/schema plan, PR template, Git branch/review workflow and screenshot placeholders |
| Secrets | Original plaintext database password removed; `.env` ignored; example contains placeholders only |

## Verified locally

- Maven `verify` compiles, tests, packages and checks coverage.
- Nine default tests pass; the conditional MySQL test is skipped when `MYSQL_TEST_URL` is absent.
- Service/controller line coverage is 100% in the generated JaCoCo report. This scope does not mean the whole application has 100% coverage.
- The Postman collection parses as JSON and contains 17 operations.
- `docker compose --env-file .env.example config --quiet` validates the Compose structure.
- The student verified data preservation by creating a member/tournament registration, running `docker compose down` without deleting the volume, and restarting with `start.ps1`. Virginia Park remained present with one player. The post-restart UI is captured in `docs/screenshots/docker-data-persistence.png`; this is not a backup/restore test.
- PowerShell and Git Bash launchers were each tested in isolated source copies with no `.env` and fresh disposable MySQL volumes, on ports 18080 and 18081. Both reached API health `UP`. Existing `.env` preservation was verified for both launchers, and the original project's credential file was unchanged. Docker build layers were cached; Linux/macOS execution was not separately verified.

## Environment limits and remaining delivery evidence

- The student successfully ran `docker compose up --build -d`: MySQL became healthy, the application logged `Started VipGolfClubApplication`, and the UI opened. Evidence is saved in `docs/screenshots/docker-running.png`.
- The real-MySQL migration test is configured for CI and can be run locally against a disposable database; no MySQL test credentials were supplied for this run. H2 tests are not proof of MySQL migration compatibility.
- GitHub Actions completed successfully for commit `173f839`, as shown in `docs/screenshots/github-actions-success.png`. Each subsequent push starts a new run whose result must be checked separately. No container publication or PR review is claimed.
- AWS Academy Learner Lab RDS instance `vip-golf-db` is available (MySQL 8.4.11). The local Java application started against RDS using the `aws` profile and a regional CA truststore with hostname verification. Health and member creation/retrieval were demonstrated. The API itself has not been deployed to EC2/ECS.
- Screenshots cover the UI, Swagger, MySQL registration, coverage, Docker and RDS. Eleven reviewed Postman images are indexed in `docs/screenshots/postman/README.md`. All eleven show successful data results; the corrected location search uses `RDS` and returns RDS Golf Course.
- The application is an academic staff-management app with no authentication. Public deployment requires access controls as described in README.
- This OneDrive workspace can lock generated directories: one `clean` attempt could not delete `target/classes`. `verify` can run without deleting the directory. If this recurs, close processes using the directory, pause syncing or use a non-synced checkout, then retry `clean verify`.

RDS connection steps and issues (authentication error 1045 and repeated certificate aliases) are recorded in README. Five RDS screenshots are included, including the visually reviewed replacement `rds-startup-connection1.png` with the database password covered. The original `rds-startup-connection.png` remains ignored by Git. Rotate the previously exposed RDS password. The security-group screenshot needs a wider capture to display the full `/32` source.

Remaining delivery work: confirm the final CI result and submit the GitHub repository link through Teams. A wider RDS security-group screenshot is an evidence-quality improvement. Docker Hub publishing is optional; the current publishing workflow is manual, whereas the optional assignment extension describes publishing on merge to the primary branch.
