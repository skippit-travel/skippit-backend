# skippit-back

Spring Boot 3 backend for Skippit: REST API, authentication, chat (STOMP over WebSocket), media
uploads to S3-compatible storage and the Nausys yacht sync. The frontend lives in `../skippit-web`.

## Prerequisites

- JDK 21 (the Maven wrapper downloads Maven)
- Docker with Compose, for PostgreSQL 18, MinIO and Mailpit

## Quick start

From this directory:

```bash
docker compose -f dev_setup/docker-compose.yml up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

The API listens on `http://localhost:8080`. The `dev` profile needs no secrets: it ships dummy
values that work only against the local services. Emails land in Mailpit at
`http://localhost:8025`. Flyway creates the schema and reference data on first start.

Then start the frontend from `../skippit-web` (see its README) and open `http://localhost:3000`.
Create an account through **Signup**.

Stop everything with Ctrl+C and `docker compose -f dev_setup/docker-compose.yml down`. Named
volumes keep the data.

## Tests

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw test
```

`contextLoads` needs the local PostgreSQL. CI (`.github/workflows/test.yml`) runs the same command
against a PostgreSQL service on every pull request. The storage integration tests are opt-in; see
`docs/media-storage.md`.

## Configuration

- `application.yml` holds the shared defaults; `application-stag.yml` and `application-prod.yml`
  hold the non-sensitive values of those environments.
- Secrets are never committed. Deployments supply them as environment variables using Spring's
  own names (`.env.example` lists them all).
- For real provider credentials locally, use the gitignored `application-local.yml` (profile
  `local`, the default). See `docs/local-development.md`.

## Database

Flyway applies `src/main/resources/db/migration` at startup and Hibernate only validates the
schema. Every schema change is a new migration. `releases/` and `scripts/` are not applied by the
application.

## More

- `docs/local-development.md`: local services, private configuration, social provider setup
- `docs/operations.md`: Docker image, production on yeet, rollback, external database, backups
- `docs/routing-and-auth.md`: origins, refresh cookie, request protection, edge proxy contract
- `docs/media-storage.md`: S3 storage, deletion queue, snapshot transfer, storage tests
