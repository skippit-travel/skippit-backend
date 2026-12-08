# skippit-back

Backend of Skippit, a marketplace for booking yachts and skippers. It serves the REST API, login
(JWT and social providers), chat (STOMP over WebSocket), media uploads to S3-compatible storage and
the Nausys yacht sync.

Related repositories, usually checked out next to this one:

- `../skippit-web`: the Next.js frontend.
- `../skippit-hosting`: the production media storage app (MinIO).

## Stack

Java 21, Spring Boot 4.2 (Maven wrapper), PostgreSQL 18 with Flyway, Hibernate with JPA
Specifications and QueryDSL, Spring Security (OAuth2 resource server for JWTs), Jackson 3,
Thymeleaf for emails, AWS SDK for S3, Braintree payments.

## Commands

```bash
docker compose -f dev_setup/docker-compose.yml up -d    # PostgreSQL 5432, MinIO 9000/9001, Mailpit 8025
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # API on http://localhost:8080
SPRING_PROFILES_ACTIVE=dev ./mvnw test                  # needs the PostgreSQL above
./mvnw -q -Dtest=AccessTokenUtilsTest test              # one test class
```

The `dev` profile carries dummy secrets that only work against the Compose services, so no
configuration is needed. CI (`.github/workflows/test.yml`) runs the full test suite on every pull
request.

## Verifying a change

Tests cover only part of the code, so exercise the change on a running backend:

1. Start the Compose services and the backend with the `dev` profile (above). Flyway builds the
   schema and reference data on first start.
2. Create a user through the frontend signup at `http://localhost:3000`, or with
   `POST /authentication/register` (see `RegisterDto`), with the headers shown in step 3.
3. Log in. Every non-GET `/authentication/**` request needs an allowed `Origin` and
   `X-Skippit-Request: 1`:

   ```bash
   curl -s -X POST http://localhost:8080/authentication/token \
     -H 'Content-Type: application/json' -H 'Origin: http://localhost:3000' -H 'X-Skippit-Request: 1' \
     -d '{"grant_type":"password","scope":"token","username":"user@example.test","password":"..."}'
   ```

4. Call `/api/**` with `Authorization: Bearer <access_token>`.
5. Read sent emails in Mailpit at `http://localhost:8025`, or through its API:
   `GET http://localhost:8025/api/v1/messages`.
6. Uploaded media lands in the `skippit-media` bucket at `http://localhost:9000/skippit-media/`.

## Code layout

Code lives in `src/main/java/com/skippit`, one flat package per feature. A feature package holds
its controllers (`*Rest`), services, entities, repositories, DTOs, static `Transform*` mappers, JPA
Specifications and QueryDSL predicates. A `*Facade` combines several services for one use case.

| Package | Contents |
| --- | --- |
| `booking`, `availability`, `search` | bookings, calendars, public search |
| `product`, `skipper`, `yacht` | `Product` is the shared base entity of skippers and yachts |
| `listing`, `review` | business listing flow with admin review; customer reviews |
| `messaging` | chat over STOMP |
| `user`, `company`, `payment` | accounts, roles, registration, settings; companies; payouts and Braintree |
| `location`, `reference`, `settings` | countries to areas; languages, qualifications, tags (`/api/commons`); Skippit settings |
| `email`, `newsletter`, `storage` | outgoing mail; newsletter; uploads, S3 media, deletion queue |
| `nausys` | Nausys yacht sync (`dto/` holds its API types) |
| `security` | JWT, login, social providers, `SecurityConfig`; routes under `/authentication` |
| `common` | shared bases (`AbstractService`, `AbstractRepository`, `BaseModel`), validation, utils |
| `config` | app-wide Spring configuration |

Admin controllers (`/api/admin/**`) live in the feature they administer. Flyway migrations are in
`src/main/resources/db/migration`. Email templates are rows in the database, seeded by
`V2__reference_data.sql`.

## Conventions

- Services extend `AbstractService`, which makes them `@Transactional`.
- Use constructor injection, without `@Autowired` on a single constructor.
- Controllers return the body type directly. Report errors by throwing Spring's
  `ResponseStatusException` from the service that finds the problem. Do not build error
  `ResponseEntity`s or return null.
- Admin routes go under `/api/admin/**`, where `SecurityConfig` enforces the admin role. Do not
  add role checks inside controllers. Every admin collection has the same contract: `GET` list,
  `POST` create, `PUT /{id}` update, `DELETE /{id}`.
- Look up owner-only resources by id and owner together, and return 404 when they do not match.
- Every schema change is a new migration `V<n>__description.sql`. Never edit an applied one.
  Hibernate only validates the schema (`ddl-auto: validate`).
- JSON is Jackson 3 (`tools.jackson`). Inject Spring's `JsonMapper` to parse JSON and build trees
  with `JsonNodeFactory.instance`. Never import Jackson 2 (`com.fasterxml.jackson.databind`), which
  some libraries still pull in. Only the annotations keep the `com.fasterxml.jackson.annotation`
  package.
- No comments, except to explain code a reader would mistake for a bug. No Javadoc.

## Gotchas

- `@CurrentUser` finds the user through the `currentUserService` bean by name in SpEL. The
  compiler cannot see that dependency, so do not rename or remove the bean.
- `UploadFacade.upload` must run outside a transaction (`Propagation.NEVER`): it writes to S3
  before it saves the database row.
- `/api/**` accepts only the bearer token. The refresh cookie alone never authenticates.
- The Nausys sync runs only when `skippit.nausys.scheduler.enabled` is true. Production leaves it
  off.
- Spring ignores `Host` and `Forwarded` headers. Links and callbacks always come from
  configuration (`skippit.web.*`).

## Configuration

- `application.yml` holds shared defaults; `application-{dev,stag,prod}.yml` override them per
  environment.
- Secrets come from environment variables with Spring's own names. `.env.example` lists them all.
  Never commit secrets.
- Developers may keep real provider credentials in the gitignored `application-local.yml`
  (profile `local`, the default). Do not read or edit it.

## Deployment

Production runs on yeet (`yeet/compose.yml`) at `https://api.skippit.gr`. The **Deploy to yeet**
GitHub Actions workflow deploys it on manual dispatch. Never deploy, roll back or change yeet
secrets unless asked. Details are in `docs/operations.md`.

## Further reading

- `docs/local-development.md`: local services, private configuration, social provider setup
- `docs/routing-and-auth.md`: allowed origins, refresh cookie, request protection, edge proxy
- `docs/media-storage.md`: S3 storage, deletion queue, opt-in storage integration tests
- `docs/operations.md`: Docker image, production on yeet, rollback, backups, external database
- `.plans/`: past and current implementation plans
