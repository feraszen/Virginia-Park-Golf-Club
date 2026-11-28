# Virginia Park Golf Club

[![CI](https://github.com/feraszen/Virginia-Park-Golf-Club/actions/workflows/ci.yml/badge.svg)](https://github.com/feraszen/Virginia-Park-Golf-Club/actions/workflows/ci.yml)

**VIP Golf Club** is a Java 21 / Spring Boot 3.5.6 application for members, tournaments and member registrations. It includes a Thymeleaf / Bootstrap 5 interface, REST API, OpenAPI documentation, Flyway-managed MySQL schema, automated tests and deployment configuration.

## Run with Docker Compose

Prerequisites: Docker Engine/Desktop running with Compose v2.

After cloning, run one launcher command. It generates local database credentials when `.env` does not exist, then builds and starts the API and MySQL. An existing `.env` is preserved, so restarting does not change credentials for an existing database volume. No host Java, Maven, MySQL installation or manual schema setup is required.

PowerShell on Windows:

```powershell
.\start.ps1
```

Git Bash, Linux or macOS:

```bash
bash ./start.sh
```

If Windows blocks script execution, invoke this repository's script for this process only with `powershell -ExecutionPolicy Bypass -File .\start.ps1`, or use the Git Bash command above. Review scripts before running them.

For manual configuration instead of a launcher:

```powershell
Copy-Item .env.example .env
# Edit .env and replace both password placeholders.
docker compose up --build -d
docker compose logs -f vip-golf-app
```

Open [the club UI](http://localhost:8080), [Swagger UI](http://localhost:8080/swagger-ui.html), [OpenAPI JSON](http://localhost:8080/v3/api-docs) or [health](http://localhost:8080/actuator/health). The database persists in the `mysql-data` volume. `docker compose down` stops the services and preserves data. MySQL is reachable only within the Compose network by default.

The first build needs internet access and can take several minutes. After the containers start, wait for `Started VipGolfClubApplication` in the app logs before opening the UI. If another application uses port 8080, stop it or set `VIP_GOLF_PORT` to a free host port before launching (for example, `$env:VIP_GOLF_PORT='8081'` in PowerShell or `export VIP_GOLF_PORT=8081` in Bash); then open that port instead. Changing `.env` passwords does not update users in an already initialized MySQL volume: preserve the file or change the database user's password deliberately. Do not delete the volume to fix a login problem if it contains data you need.

Persistence was manually verified: after creating a member, tournament and registration, the student ran `docker compose down` without `-v`, restarted with `.\start.ps1`, and confirmed Virginia Park still showed one player. See [the post-restart screenshot](docs/screenshots/docker-data-persistence.png). This checks preservation through container recreation; it is not a backup/restore test. Docker's database is separate from the local MySQL and AWS RDS databases.

The UI supports listing/adding members and tournaments and registering a member. Update, delete and the six searches are available through REST/Swagger/Postman. Bootstrap loads from a CDN; the local stylesheet supplies the core club theme.

## Run with local MySQL

Install JDK 21, MySQL 8.4 and optionally Maven 3.9+. Create an empty `vip_golf_club` database and a dedicated database user with schema migration and application privileges on that database. Do not use the MySQL root account as the application user.

```powershell
$env:SPRING_PROFILES_ACTIVE='local'
$env:SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/vip_golf_club'
$env:SPRING_DATASOURCE_USERNAME='your-database-user'
$env:SPRING_DATASOURCE_PASSWORD='your-local-password'
.\mvnw.cmd spring-boot:run
```

On Git Bash/Linux/macOS, set the same variables with `export` and use `./mvnw`. On Linux, `chmod +x mvnw` if necessary. `.env` is read by Compose, not automatically by Spring Boot when running Maven. Flyway applies `V1__club_schema.sql`; Hibernate validates rather than mutating the production schema. Do not edit an already applied migration; add `V2__...sql` for changes.

The Maven Wrapper has a null-safe Windows directory-link check for PowerShell 5.1. If the local Java installation lacks your organization's trusted CA, use a correctly configured JVM truststore. On Windows, a session-specific option is `$env:MAVEN_OPTS='-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NONE'`. Do not disable TLS verification. In an environment that overrides Java's user home, pass `"-Dmaven.repo.local=C:/Users/Feras Keyin/.m2/repository"` to Maven or configure a writable local repository in your own settings.

## Test and package

```powershell
.\mvnw.cmd clean verify
java -jar target/vip-golf-club-1.0.0.jar
```

Tests use an isolated H2 database and require no MySQL credentials. `MemberServiceTest` and `TournamentServiceTest` use Mockito; `ClubIntegrationTest` uses MockMvc with real services/repositories to cover CRUD, all searches, registration, duplicate email/registration, missing IDs, invalid dates/money, UI forms and OpenAPI. JaCoCo enforces **80% line coverage across services and controllers** during `verify`. The report is `target/site/jacoco/index.html`; DTOs, entities, mappers, configuration and exceptions are outside this gate.

For a real MySQL migration/persistence check, point these variables to a **disposable, empty test database**, then run:

```powershell
$env:MYSQL_TEST_URL='jdbc:mysql://localhost:3306/vip_golf_test'
$env:MYSQL_TEST_USERNAME='your-test-user'
$env:MYSQL_TEST_PASSWORD='your-test-password'
.\mvnw.cmd '-Dtest=MySqlMigrationTest' test
```

This opt-in test applies Flyway, validates Hibernate mappings and rolls back its test records. Flyway schema changes remain in the test database. Docker and AWS must also be verified in their target environments; H2 cannot verify those platforms.

## REST API

Bodies and results use DTOs; IDs and relationship ID lists are read-only. All dates are ISO `yyyy-MM-dd`; money is decimal with at most two fractional digits. Membership types: `MONTHLY`, `ANNUAL`, `LIFETIME`. Member start dates cannot be future dates. Zero entry fee or prize is allowed. Phone searches match substrings as entered; location/name searches are case-insensitive substrings. Email is trimmed and normalized to lowercase before persistence.

| Method | Endpoint | Result |
| --- | --- | --- |
| POST | `/api/members` | Create member, 201 + Location |
| GET | `/api/members` | List members |
| GET / PUT / DELETE | `/api/members/{id}` | Read / update / delete |
| POST | `/api/tournaments` | Create tournament, 201 + Location |
| GET | `/api/tournaments` | List tournaments |
| GET / PUT / DELETE | `/api/tournaments/{id}` | Read / update / delete |
| POST | `/api/tournaments/{tournamentId}/members/{memberId}` | Register member |
| GET | `/api/members/search/name?name=Alex` | Search member name |
| GET | `/api/members/search/membership-type?type=ANNUAL` | Search membership type |
| GET | `/api/members/search/phone?phone=709` | Search phone |
| GET | `/api/members/search/tournament-start-date?date=2027-06-01` | Members registered in tournaments starting on date |
| GET | `/api/tournaments/search/start-date?date=2027-06-01` | Search tournament start date |
| GET | `/api/tournaments/search/location?location=Virginia` | Search location |

Member request:

```json
{"memberName":"Alex Green","memberAddress":"12 Park Road","memberEmail":"alex@example.com","memberPhoneNumber":"709-555-0100","membershipStartDate":"2020-01-01","membershipType":"ANNUAL"}
```

Tournament request:

```json
{"startDate":"2027-06-01","endDate":"2027-06-02","location":"Virginia Park","entryFee":50.00,"cashPrizeAmount":1000.00}
```

Deletion returns 204. Missing resources return 404; validation/type/body errors return 400; duplicate email or registration returns 409. Error JSON contains `timestamp`, `status`, `message`, `path` and a field `errors` map. Related records survive deletion; only the registration rows are removed. Registration uses a database row lock and a composite join-table primary key.

Import [the Postman collection](postman/VIP_Golf_Club.postman_collection.json), set `baseUrl`, and run it in order against an empty database. Creation requests save resource IDs for subsequent requests. It covers all 17 API operations and deletes its created records at the end. Use a fresh email if a previous run was interrupted.

## Architecture and patterns

`controller → service → repository → MySQL` is the request flow. `entity`, `dto`, `mapper`, `exception` and `config` packages hold their named responsibilities. Constructor injection supplies Spring singleton service/mapper beans. JPA repositories implement the Repository pattern; services define transaction boundaries and business rules. DTOs use Lombok `@Builder` to make construction explicit. Mapping beans prevent persistence entities and bidirectional relationships from leaking into JSON. See [architecture and schema decisions](docs/ARCHITECTURE.md).

```mermaid
erDiagram
    MEMBERS ||--o{ MEMBER_TOURNAMENTS : registers
    TOURNAMENTS ||--o{ MEMBER_TOURNAMENTS : includes
    MEMBERS {
        bigint id PK
        varchar member_email UK
        varchar membership_type
        date membership_start_date
    }
    TOURNAMENTS {
        bigint id PK
        date start_date
        date end_date
        decimal entry_fee
        decimal cash_prize_amount
    }
    MEMBER_TOURNAMENTS {
        bigint member_id PK,FK
        bigint tournament_id PK,FK
    }
```

## AWS RDS deployment

### Completed Learner Lab connection

On 2026-11-28, the application ran locally against Amazon RDS in AWS Academy Learner Lab (`us-east-1`). RDS instance `vip-golf-db` uses MySQL 8.4.11, `db.t4g.micro`, Single-AZ and 20 GiB storage with storage autoscaling disabled. The initial database is `vip_golf_club`. Public accessibility was enabled for the local demonstration, with the `vip-golf-rds-sg` inbound MySQL rule restricted to the student's current public IPv4 address (`/32`) on TCP 3306.

The `aws` profile was selected and datasource credentials supplied through session environment variables. The regional RDS CA bundle was downloaded from `https://truststore.pki.rds.amazonaws.com/us-east-1/us-east-1-bundle.pem`. Its three CA certificates were imported individually into `target/rds/rds-truststore.p12`. This generated truststore is ignored by Git. The packaged application was launched using that truststore and `sslMode=VERIFY_IDENTITY`, preserving certificate and hostname verification. The Docker application was stopped first to free port 8080.

Example launch after configuring the datasource environment variables and creating the truststore:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'aws'
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://YOUR_RDS_ENDPOINT:3306/vip_golf_club?sslMode=VERIFY_IDENTITY'
$env:SPRING_DATASOURCE_USERNAME = 'admin'
$rdsPassword = Read-Host 'Enter your RDS password' -AsSecureString
$env:SPRING_DATASOURCE_PASSWORD = [System.Net.NetworkCredential]::new('', $rdsPassword).Password
Remove-Variable rdsPassword
$trustStorePath = (Resolve-Path 'target/rds/rds-truststore.p12').Path
java "-Djavax.net.ssl.trustStore=$trustStorePath" "-Djavax.net.ssl.trustStoreType=PKCS12" "-Djavax.net.ssl.trustStorePassword=changeit" -jar 'target/vip-golf-club-1.0.0.jar'
```

`changeit` protects the public CA truststore; it is not the database password. Recreate the truststore if `mvn clean` removes `target`. A dedicated application database user should replace the lab master user for a longer-lived deployment.

Observed results: TCP connectivity succeeded, application startup completed, the health endpoint returned `UP`, and `RDS Test Member` was added and retrieved through the API. Evidence: [RDS available](docs/screenshots/rds-available.png), [application startup](docs/screenshots/rds-startup-success.png), [member API](docs/screenshots/rds-member-api.png) and [security group](docs/screenshots/rds-security-group.png). The current security-group screenshot cuts off the full source CIDR; replace it with a wider capture for clearer evidence.

Issues encountered and resolution:

- MySQL error 1045 (`Access denied`) prevented startup. Setting the correct RDS username/password in the same PowerShell session resolved authentication; no firewall expansion or TLS bypass was needed.
- Re-running CA imports failed because the certificate aliases already existed. `keytool -list` confirmed all three trusted certificate entries; the existing truststore was reused.
- The original startup screenshot included a plaintext database password and remains excluded from Git. The owner supplied a replacement with the password covered; [the reviewed replacement](docs/screenshots/rds-startup-connection1.png) shows the active `aws` profile and startup command. Rotate the previously exposed password in RDS.

The API process remains on the student's computer; the database is hosted on RDS. No EC2/ECS application deployment or public application URL is claimed. The lab's public endpoint is for the restricted demonstration; remove resources when the exercise is complete according to the lab's instructions.

### Further deployment plan

1. Create an RDS MySQL 8.4 database in private subnets with backups enabled. Create the application database and dedicated user. Permit port 3306 only from the application security group.
2. Run `mvn verify` and build the Docker image. Push it to your chosen registry. Launch it on an EC2 instance or ECS task with network access to RDS.
3. Set `SPRING_PROFILES_ACTIVE=aws`, `SPRING_DATASOURCE_URL=jdbc:mysql://YOUR_RDS_ENDPOINT:3306/vip_golf_club?sslMode=VERIFY_IDENTITY`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. Inject secrets through AWS Secrets Manager or an equivalent deployment secret mechanism.
4. Obtain the applicable Amazon RDS CA bundle from AWS and trust it in the runtime JVM truststore. The `aws` profile requires certificate and hostname verification. Confirm connectivity and migrations before routing traffic.
5. Put the application behind an HTTPS load balancer. Verify `/actuator/health`, Swagger, member creation, tournament creation and registration. Review logs for migration errors, configure monitoring and test a database restore.

This academic application has no authentication/authorization. Before making it internet-accessible, add staff authentication, role checks, CSRF protection for browser forms and appropriate API access controls. Deployment files prepare the runtime; they do not provision AWS resources or claim a completed deployment.

## Git and CI/CD workflow

Use `main` for reviewed deliverable code, `develop` for integration, and focused branches such as `feature/member-management`, `feature/tournament-management`, `feature/docker-support`, `feature/github-actions`. Open a pull request into `develop`, include the problem/change and test evidence, require green CI and review, then promote `develop` into `main`. Protect `main` and require status checks. Do not invent past commits or reviews.

For subsequent changes, use a feature branch, review the diff and run verification before committing:

```bash
git switch -c feature/your-next-change
git diff
git add .
git commit -m "Describe the change"
git push -u origin feature/your-next-change
```

CI starts a disposable MySQL 8.4 service, runs `mvn verify` including the MySQL migration test, uploads test/coverage reports, builds Docker and checks one-command Compose startup through the API health endpoint on pushes and PRs. CI database credentials are derived from the workflow run ID and apply only to that ephemeral service; production credentials come from deployment secrets. The optional Docker publishing workflow is **manual on main**, to avoid publishing before registry secrets are configured. Add repository secrets `DOCKER_USERNAME` and `DOCKER_PASSWORD`, then run it from Actions. Images are tagged with the Git commit SHA. Publishing a container does not deploy AWS.

## Submission evidence and audit

The [point-by-point QAP requirements review](docs/QAP_REQUIREMENTS_REVIEW.md) compares the original assignment with the implementation and evidence. All eleven required Postman feature categories have reviewed screenshots showing successful data results, including a matching `location=RDS` search. Docker startup is available through `start.ps1` or `start.sh`, which generate the initial `.env` automatically. Both launchers were exercised against isolated fresh databases and returned health `UP`; existing credential files were preserved. The optional automatic merge-to-Docker-Hub publication is not complete; the current publication workflow is manual.

Implementation and documentation were created with AI coding assistance. The student performed the manual API, database, Docker and RDS setup/demonstrations described here. The student should follow the course's assistance rules and be able to explain the submitted design and code.

See [the audit](docs/PROJECT_AUDIT.md) and [screenshot checklist](docs/screenshots/README.md). Local MySQL startup, API flows, Maven verification, Docker Compose startup and a local API connection to AWS RDS have been demonstrated. Screenshots cover the UI, Swagger, coverage, MySQL registration, Docker and RDS. Postman feature evidence is complete. A wider RDS security-group capture would improve source-CIDR visibility. Submit the repository link through Teams after final review.

Compatibility references: [Spring Boot 3.5 system requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html) and [springdoc compatibility](https://springdoc.org/v2/faq.html).
