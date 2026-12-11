# skippit-back

Spring Boot 4 backend for Skippit: REST API, authentication, chat (STOMP over WebSocket), media
uploads to S3-compatible storage and the Nausys yacht sync.

| Repository | Contents |
| --- | --- |
| `skippit-back` (this one) | backend API |
| `skippit-web` | Next.js frontend |
| `skippit-hosting` | production media storage (MinIO) |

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
values that work only against the local services. Flyway creates the schema and reference data on
first start.

| Service | Address |
| --- | --- |
| PostgreSQL | `localhost:5432`, database, user and password `skippit` |
| MinIO (S3) | `http://localhost:9000`, console `http://localhost:9001` |
| Mailpit (caught emails) | `http://localhost:8025` |

Then start the frontend from `../skippit-web` (see its README) and open `http://localhost:3000`.
Create an account through **Signup**.

Stop the backend with Ctrl+C and the services with
`docker compose -f dev_setup/docker-compose.yml down`. Named volumes keep the data; `down -v`
deletes it.

## Tests

```bash
./mvnw test
```

The tests need Docker: they start throwaway PostgreSQL and MinIO containers through Testcontainers
and never use the local services. CI (`.github/workflows/test.yml`) runs the same command on every
pull request and before every workflow deploy.

## Configuration

- `application.yml` holds the shared defaults; `application-stag.yml` and `application-prod.yml`
  hold the non-sensitive values of those environments.
- Secrets are never committed. Deployments supply them as environment variables using Spring's
  own names (`.env.example` lists them all).
- For real provider credentials locally, use the gitignored `application-local.yml` (profile
  `local`, the default). See `docs/local-development.md`.

## Database

Flyway applies `src/main/resources/db/migration` at startup and Hibernate only validates the
schema. Every schema change is a new migration.

## Deployment

Production runs on [yeet](https://yeet.tourik.dev) at `https://api.skippit.gr`, defined in
`yeet/`. Run the **Deploy to yeet** workflow from the repository's Actions tab to deploy. See
`docs/operations.md` for secrets, rollback and backups.

## More

- `AGENTS.md`: code layout, conventions and checks, for contributors and coding agents
- `docs/local-development.md`: local services, private configuration, social provider setup
- `docs/routing-and-auth.md`: origins, refresh cookie, request protection, edge proxy contract
- `docs/media-storage.md`: S3 storage, deletion queue, storage tests
- `docs/operations.md`: Docker image, production on yeet, rollback, external database, backups
