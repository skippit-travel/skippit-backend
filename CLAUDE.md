# skippit-back

Spring Boot 4.2 (Java 21, Maven wrapper) backend for Skippit with PostgreSQL 18, Flyway, Spring
Security (JWT), STOMP chat, S3-compatible media and the Nausys yacht sync. The frontend is
`../skippit-web`. Longer docs are in `docs/`.

## Layout (`src/main/java/com/skippit`)

- `rest/` controllers by area (`admin`, `bookings`, `listings`, `settings`, ...); routes start with
  `/api`, `/api/admin` or `/authentication` (the latter in `security/rest/`).
- `service/` business logic. Services extend `AbstractService`, which is `@Transactional`.
  `*Facade` classes combine several services for one use case.
- `model/` JPA entities, `repository/` Spring Data repositories, `dto/` request/response types.
- `transform/` static `Transform*` mappers between entities and DTOs.
- `security/` JWT, login, social providers, `SecurityConfig`. `feature/messaging/` is chat.
- `nausys/` the Nausys sync; `NausysSyncScheduler` runs it when `skippit.nausys.scheduler.enabled`.
  `specifications/` JPA Specifications, `predicates/` QueryDSL search predicates.
- Schema: `src/main/resources/db/migration` (Flyway). Hibernate only validates (`ddl-auto: validate`).

## Commands

```bash
docker compose -f dev_setup/docker-compose.yml up -d    # PostgreSQL, MinIO, Mailpit
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # http://localhost:8080
SPRING_PROFILES_ACTIVE=dev ./mvnw test                  # contextLoads needs the PostgreSQL above
```

The `dev` profile has dummy secrets and sends mail to Mailpit (`http://localhost:8025`, API at
`/api/v1/messages`). CI (`.github/workflows/test.yml`) runs the tests on every pull request.

## Conventions

- Admin-only routes live under `/api/admin/**`; `SecurityConfig` enforces the role. Do not add
  inline role checks in controllers.
- Owner-only resources: look them up by id and owner, and return 404 when they do not match.
- Controllers return the body type directly. Errors are Spring's `ResponseStatusException`, thrown
  from the service that finds the problem; do not build error `ResponseEntity`s or return null.
- Schema changes are new Flyway migrations (`V<n>__description.sql`); never edit an applied one.
- Constructor injection; no `@Autowired` on single constructors.
- JSON is Jackson 3 (`tools.jackson`). Inject Spring's `JsonMapper` to parse JSON; build trees with
  `JsonNodeFactory.instance`. Never import Jackson 2 (`com.fasterxml.jackson.databind`), which some
  libraries still pull in; only the annotations keep the `com.fasterxml.jackson.annotation` package.
- No comments except to explain code a reader would mistake for a bug. No Javadoc.
- `@CurrentUser` resolves the user through the `currentUserService` bean by name in SpEL, so the
  compiler cannot see that dependency.
- `UploadFacade.upload` must run outside a transaction (`Propagation.NEVER`): it writes to S3 first.
- Auth POSTs need `Origin: http://localhost:3000` and `X-Skippit-Request: 1`
  (`AuthenticationRequestGuard`). Login body: `{"grant_type":"password","username":...,"password":...}`.

## Configuration

- `application.yml` shared defaults; `application-{dev,stag,prod}.yml` per environment.
- Secrets come from environment variables with Spring's names (`.env.example`). Never commit them.
