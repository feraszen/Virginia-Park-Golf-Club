# QAP requirements review

Review date: 2026-11-28. Baseline reviewed: commit `8846485`. Evidence update: four additional Postman captures reviewed after the baseline audit. Source of requirements: the original QAP text supplied by the student, rather than the earlier expanded implementation brief.

## Review method and conclusion

Reviewed the entities, DTOs, mappers, REST/UI controllers, services, repositories, Flyway migration, Maven configuration, tests, Docker files, workflows, README and saved evidence. Rechecked the local test/coverage reports, parsed the Postman collection, checked local documentation links and compared the local Git revision with GitHub. The latest baseline CI run completed successfully: [run 46193638505](https://github.com/feraszen/Virginia-Park-Golf-Club/actions/runs/46193638505). Tests were not rerun during this documentation-only review: the code is unchanged from that passing run.

**Conclusion:** all required data fields and API behaviors are implemented. Docker execution and the minimum AWS RDS connection were demonstrated. All eleven required feature categories have reviewed Postman screenshots showing successful data results; the corrected location search returns RDS Golf Course. A subsequent improvement added one-command PowerShell/Bash launchers that generate `.env` automatically and preserve existing credentials; both were tested with isolated fresh databases. The optional merge-to-Docker-Hub extension is not complete: CI builds images successfully, but publication is manual and no successful registry push is evidenced. Teams submission has not been confirmed.

This is a completion-based assignment; these findings are not a grade prediction or a claim that partial work cannot be submitted.

## 1. Scenario and design

| Required behavior | Actual implementation | Assessment |
| --- | --- | --- |
| Spring Boot REST API backed by a database | Spring Boot MVC controllers call transactional services and Spring Data JPA repositories; MySQL/Flyway persistence | Complete |
| Club memberships and tournaments | `Member`, `Tournament`, `MembershipType` entities and DTOs | Complete |
| Register members and track participants | Bidirectional many-to-many relationship via `member_tournaments`; tournament responses expose participant IDs in `memberIds` | Complete |
| Software design patterns | Repository pattern, constructor dependency injection, service transaction boundaries, DTO mapping and Lombok builders; documented in README | Complete |
| Honest account of work and limitations | README documents RDS problems, local API/cloud database distinction, manual publishing and outstanding evidence | Complete documentation, with learning/authorship caveat below |

The implementation was produced with AI coding assistance and manually configured/exercised by the student during the recorded walkthrough. Independent understanding and course permission to use such assistance cannot be established by repository inspection. The student should explain the code in their own words and follow the instructor's rules rather than present generated work as wholly unaided work.

## 2. Member model

Source: `src/main/java/ca/keyin/vipgolfclub/entity/Member.java`, `MembershipType.java`, `dto/MemberDTO.java` and Flyway V1.

| Required field | Actual property / database mapping | Assessment |
| --- | --- | --- |
| Auto-generated ID | `Long id`, `@GeneratedValue(IDENTITY)`, MySQL `AUTO_INCREMENT` | Complete |
| Full name | `memberName` / `member_name` | Complete |
| Mailing address | `memberAddress` / `member_address` | Complete |
| Email address | `memberEmail` / `member_email`, unique and validated | Complete |
| Phone number | `memberPhoneNumber` / `member_phone_number` | Complete |
| Membership start date | `LocalDate membershipStartDate` / `membership_start_date` | Complete |
| Annual, monthly, lifetime | Enum `ANNUAL`, `MONTHLY`, `LIFETIME`, persisted as named values | Complete |

Uppercase enum values represent the three requested membership types; they are not missing types. Server-generated IDs and relationship lists are read-only in JSON input.

## 3. Tournament model

Source: `entity/Tournament.java`, `dto/TournamentDTO.java`, `mapper/TournamentMapper.java` and Flyway V1.

| Required field | Actual property / database mapping | Assessment |
| --- | --- | --- |
| Auto-generated ID | `Long id`, `@GeneratedValue(IDENTITY)`, MySQL `AUTO_INCREMENT` | Complete |
| Start date | `LocalDate startDate` / `start_date` | Complete |
| End date | `LocalDate endDate` / `end_date` | Complete |
| Location | `location` | Complete |
| Entry fee | `BigDecimal entryFee` / `DECIMAL(12,2)` | Complete |
| Cash prize | `BigDecimal cashPrizeAmount` / `DECIMAL(12,2)` | Complete |
| Participating members | `Set<Member> members`, join table; DTO `memberIds` | Complete |

End date must not precede start date; money cannot be negative. The assignment does not require scores, tournament winners, payments or a handicap system, so these are not missing requirements.

## 4. Required API and Postman evidence

All eleven feature categories below are implemented and exercised by `ClubIntegrationTest`, including non-empty search results after registration. All eleven Postman screenshots were visually reviewed during the walkthrough. They mix local and RDS demonstrations; they are not a single collection-run report.

| Requirement | Actual endpoint | Postman evidence |
| --- | --- | --- |
| Add member | `POST /api/members` | `postman/create-member.png`, 201 |
| Retrieve members | `GET /api/members` (also `/{id}`) | `postman/get-members.png`, 200 |
| Add tournament | `POST /api/tournaments` | `postman/create-tournament.png`, 201 |
| Retrieve tournaments | `GET /api/tournaments` (also `/{id}`) | `postman/get-tournaments.png`, 200 |
| Register a member | `POST /api/tournaments/{tournamentId}/members/{memberId}` | `postman/register-member.png`, 200 and member ID |
| Member search: name | `GET /api/members/search/name?name=Alex` | `postman/search-member-name.png`, 200 and results |
| Member search: membership type | `GET /api/members/search/membership-type?type=ANNUAL` | `postman/search-membership-type.png`, 200 and results |
| Member search: phone | `GET /api/members/search/phone?phone=709` | `postman/search-member-phone.png`, 200 and results |
| Member search: tournament start date | `GET /api/members/search/tournament-start-date?date=2027-06-01` | `postman/search-members-tournament-date.png`, 200 and registered member |
| Tournament search: start date | `GET /api/tournaments/search/start-date?date=2027-06-01` | `postman/search-tournaments-start-date.png`, 200 and results |
| Tournament search: location | `GET /api/tournaments/search/location?location=RDS` | `postman/search-tournaments-location.png`, 200 and matching RDS Golf Course |

Screenshot paths in this table are relative to `docs/screenshots/`. The evidence index is [Postman README](screenshots/postman/README.md). Swagger demonstrations and automated tests support functionality but do not replace the explicitly requested Postman screenshots. All eleven required categories now have matching-result evidence.

The collection JSON parses correctly and includes 17 operations, including all six searches and the extra update/delete operations. Its default email can conflict with existing data; use a fresh test email or a disposable database for an ordered full run. Success assertions check 2xx status; stronger content checks are provided by the integration tests, not by those simple collection assertions.

## 5. Docker requirement

| Check | Actual result | Assessment |
| --- | --- | --- |
| Docker support | Java 21 multi-stage Dockerfile, Maven verification in build stage, non-root runtime | Complete |
| Database available with app | Compose includes MySQL 8.4, named volume, health check and startup dependency | Complete |
| No host Java/MySQL installation needed | Both runtimes are provided by containers | Complete |
| Actual container execution | Student built image and started both services; database healthy, app startup successful and browser UI opened | Demonstrated |
| Docker screenshot | `docs/screenshots/docker-running.png` shows `docker compose ps` and both running services | Present |
| Clone and run without manual setup | `start.ps1` / `start.sh` generate credentials when `.env` is absent and launch Compose | Implemented; both launchers verified on Windows |

The subsequent Docker improvement supplies `start.ps1` for PowerShell and `start.sh` for Bash. Each was run from an isolated source copy without `.env`, using its own Compose project, fresh database volume and alternate host port. Both created credentials and reached API health UP. Each was also exercised with existing credentials to verify the file was unchanged. The original project .env was unchanged. Docker layers were cached; this was not a first-ever internet download test. Windows PowerShell and Git Bash were tested; Linux/macOS execution was not separately tested. The Dockerfile alone needs a database; the launchers run the complete Compose environment.

## 6. Cloud deployment requirement

| Check | Actual result | Assessment |
| --- | --- | --- |
| At minimum connect API to RDS | Local packaged API successfully ran against Learner Lab RDS MySQL 8.4.11 with the `aws` profile | Minimum achieved |
| Network access | `Test-NetConnection` returned true for 3306; current source IP `/32` selected in the RDS security group | Demonstrated in walkthrough |
| Secure database connection | Regional RDS CA certificates in a JVM PKCS12 truststore; `VERIFY_IDENTITY` configured | Implemented and successful startup demonstrated |
| Data operations | RDS test member created and searched through the local API | Demonstrated |
| Deployment-step screenshots | RDS Available, security group, active profile/startup, successful startup and API result saved | Present |
| Whole API running on AWS | Java process remains on the student's PC; no EC2/ECS endpoint | Not done; beyond the stated minimum |

The screenshot of the security group truncates the source CIDR, so a wider capture would improve evidence. The active-profile screenshot contains a covered credential line; the unredacted original is ignored and not tracked. Password rotation after the earlier disclosure is not verified. No claim is made that the RDS instance will remain available after the Learner Lab session or account lifecycle changes.

## 7. Optional CI/CD

| Requested optional behavior | Actual result | Assessment |
| --- | --- | --- |
| GitHub Action builds Docker | CI builds successfully after tests and a MySQL migration check | Complete |
| Push image to Docker Hub | Manual workflow exists and references repository secrets; no successful registry publication evidence | Prepared, not demonstrated |
| Trigger on merge to master | Publishing uses `workflow_dispatch` and requires `main`; no merge trigger | **Not implemented as requested** |
| Do not publish on every PR | PR CI builds but does not publish; publishing workflow is separate | Satisfied |

`main` is this repository's primary branch. That naming difference alone is not the functional gap: the missing automated publication trigger and demonstrated Docker Hub push are the gap. Optional publication is not required to claim the minimum RDS/API outcome.

## 8. Deliverables and README

| Required deliverable | Actual state | Assessment |
| --- | --- | --- |
| GitHub repository link, no ZIP | `https://github.com/feraszen/Virginia-Park-Golf-Club`; local/remote baseline SHA matched | Ready |
| Share link through Teams | No send/submit action or confirmation in this session | Pending student action |
| Postman screenshots for each required feature | Eleven reviewed captures with data results | Complete |
| Running Docker screenshot | Included and reviewed | Complete |
| Deployment-step screenshots | RDS evidence included; actual full AWS app deployment not claimed | Minimum evidence present |
| README: search endpoints and usage | Six endpoint paths, parameter names and examples | Complete |
| README: Docker run instructions | One-command launchers, manual alternative, prerequisites, URLs, logs, alternate port and persistence | Complete |
| README: RDS connection | Actual lab configuration, profile/env variables, CA truststore and launch command | Present; full CA-import procedure is described but not supplied as a reusable script |
| README: issues and handling | Error 1045, duplicate CA aliases, Maven truststore, OneDrive locking and screenshot redaction | Complete account of encountered issues |
| Honest account of limitations | Screenshot quality limits, cloud runtime distinction, manual Docker Hub publication and platform verification limits | Documented |

## 9. Additional implementation and verification

These exceed the original minimum: member/tournament update and delete, duplicate email/registration rejection, validation with structured errors, Thymeleaf UI, Swagger, transactional cleanup of registration rows, Flyway migrations, health endpoint and coverage enforcement.

Existing local test reports show nine passing tests, zero failures/errors and one conditional MySQL test skipped. The existing JaCoCo report shows 100% line coverage for the five service/controller classes only; this is not whole-project coverage. The passing baseline GitHub workflow enables the real-MySQL test using a disposable MySQL service. No fresh tests or database writes were performed in this review.

Documentation link checks found no broken local links. Git tracks neither `.env` nor `target/`. The original credential-bearing screenshot is excluded; only the redacted replacement is published. These are repository hygiene checks, not a full security assessment.

## 10. Priorities before submitting

1. Postman feature evidence is complete: all eleven categories show data results, including the corrected `location=RDS` screenshot. Keep the evidence files with the submission.
2. Docker initial credential setup is now automatic through the tested launchers; check the updated CI smoke-test result before submission.
3. If pursuing the optional extension, implement a merge-to-primary-branch publishing trigger, configure Docker Hub secrets and verify a successful registry push. Otherwise leave it labelled optional/incomplete.
4. Improve the RDS source-CIDR screenshot and ensure the previously disclosed password is changed. Postman matching-result evidence is already complete.
5. Review the final README and latest Actions result, then submit the repository link through Teams yourself. Submission has not been performed by the assistant.

The initial review changed documentation only. A subsequent improvement added the two startup launchers, an optional host-port setting and a CI Docker startup smoke test. The README and this report have been updated to reflect the observed local results.
