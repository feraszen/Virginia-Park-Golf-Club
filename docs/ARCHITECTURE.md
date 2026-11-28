# Architecture and implementation plan

The application is a Java 21 Spring Boot MVC monolith. REST controllers and a Thymeleaf controller call transactional services, which use Spring Data JPA repositories. Entities remain inside the persistence/service layers; Lombok builder DTOs cross HTTP boundaries through mapper beans.

## Domain and schema
`members` contains identity, contact details, membership start date and the MONTHLY/ANNUAL/LIFETIME enum. Email is unique. `tournaments` contains dates, location and decimal entry fee/prize. A member owns a lazy many-to-many `member_tournaments` set. The composite primary key prevents duplicate registration; foreign keys preserve referential integrity. Deletion removes join rows without deleting related members/tournaments. Registration locks the tournament row to serialize duplicate submissions.

## API contract
Both resources support POST/GET collection and GET/PUT/DELETE by ID. Creation returns 201 with Location; deletion returns 204. Registration POST returns the tournament DTO and duplicate registration returns 409. Search paths and query parameter names are documented in README and OpenAPI. Missing resources return 404, invalid inputs 400, constraint conflicts 409. Money uses BigDecimal; dates use ISO yyyy-MM-dd. End date must be on or after start date. Lists are sorted by ID; this academic scope uses unpaged lists.

## Delivery strategy
Flyway owns the MySQL schema; Hibernate validates it. Local and AWS profiles use external credentials, with AWS requiring TLS. Docker uses Maven/Java 21 build and a non-root Java 21 runtime. Compose waits for healthy MySQL. GitHub Actions runs verify (including an 80% service/controller line coverage gate), packages the jar, and builds the image. A manual publishing workflow can push a release to Docker Hub with secrets.

## Testing strategy
JUnit/Mockito isolate services; MockMvc integration tests exercise the real service, JPA, validation, error handling and Thymeleaf using H2 in MySQL mode. Flyway is disabled only for H2 tests. A separate opt-in MySQL profile validates the production migrations against a disposable database. H2 does not establish MySQL compatibility: run the MySQL check or Compose before deployment. No AWS infrastructure or remote Git operations are performed by generating this project.
