# Contents
- [Prerequisites](#prerequisites)
- [Installation instructions](#installation-instructions)
    - [Configurations](#configurations)
    - [Initialize Databases](#initialize-databases)
- [Build & Deploy](#build--deploy)
  - [Build with Docker](#build-with-docker)
  - [Deploy with Docker](#deploy-with-docker)


# Prerequisites
- JDK 17
- PostgreSQL 18 (or the PostgreSQL 18 container in `dev_setup`)
- Maven 3 (or you can use the maven wrapper provided)


# Installation instructions

## Configurations

`application.yml` holds the shared defaults. `application-stag.yml` and
`application-prod.yml` hold the non-sensitive values of those environments.
Secrets are never committed: supply them as environment variables using
Spring's own names, which always win over the yml files (see `.env.example`).

For local development:

1. Copy `application-dev.yml` to `application-local.yml` (gitignored; `local`
   is the default active profile).
2. Adjust the database credentials if you are not using the provided docker
   postgres.
3. Create the upload directories and set their paths in `application-local.yml`
   ```bash
   mkdir -p /<path_on_your_system>/uploads/docs
   mkdir -p /<path_on_your_system>/uploads/images
   ```
4. Add the secrets listed at the top of `application-dev.yml` to
   `application-local.yml`. The JWT secret and the three social secrets are
   required for startup.

## Database

Flyway applies `src/main/resources/db/migration` at startup, before the application accepts traffic. Hibernate validates the schema and does not change it. A fresh database needs an empty schema owned by the application role; that role is not a superuser.

PostgreSQL 18 is the version this schema is generated for. An external managed database is configured only with environment variables:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://db.example.internal:5432/skippit?sslmode=require
SPRING_DATASOURCE_USERNAME=skippit
SPRING_DATASOURCE_PASSWORD=...
SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE=10
```

`SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE` defaults to 10 when omitted.

### Local development

If you still have the old PostgreSQL 12 data directory, remove it once:

```bash
sudo rm -rf dev_setup/postgresql/data
```

Change to `dev_setup` and run:

```bash
docker compose --env-file .env.local up -d
```

The first start of the application applies the baseline schema and the reference data (roles, languages, qualifications, tags, areas, email templates). Countries, regions, locations and the Nausys tables are filled by synchronisation, not by the migration.

To create the development test accounts, set `skippit.initialize.database=true` for that first start, then set it back to `false`. The accounts use password `skippit`:

```
thanos.tourik@gmail.com              admin
thanos.tourik+business@gmail.com     business
thanos.tourik+user@gmail.com         user
vaskort@gmail.com                    admin
vaskort+business@gmail.com           business
vaskort+user@gmail.com               user
```

Leaving the flag on tries to create the accounts again on the next start and the application fails.

### Backup, restore and adoption

`releases/` and `scripts/` are historical. They are not applied by the application. Schema changes go in a new Flyway migration.

Backup, as run on 2026-09-21:

```bash
sudo -u postgres pg_dump -Fc -d skippit > skippit.dump
```

Restore into a new PostgreSQL 18 instance and adopt an existing database once. Adoption runs in a single transaction; a failure leaves the restored copy unchanged. Use `adopt-production.sql` for production and `adopt-staging.sql` for staging.

```bash
createdb -O skippit skippit
pg_restore --no-owner --role=skippit -d skippit skippit.dump
psql -d skippit -v ON_ERROR_STOP=1 --single-transaction -f src/main/resources/db/adoption/adopt-production.sql
```

Start the application once so Flyway records versions 1 and 2 as already applied, without running them:

```bash
SPRING_FLYWAY_BASELINEONMIGRATE=true SPRING_FLYWAY_BASELINEVERSION=2
```

Remove both variables for every later start. Flyway then applies only migrations newer than 2.


# Build & Deploy

One image serves every environment. The profile selects the non-sensitive
values and the env file supplies the secrets (see `.env.example`).

## Build with Docker

```bash
docker compose build
```

## Run with Docker

```bash
docker run \
  --name skippit-back-production -d \
  --publish 127.0.0.1:8080:8080 \
  --add-host=host.docker.internal:host-gateway \
  -e SPRING_PROFILES_ACTIVE=prod \
  --env-file /web-pub/production/back.env \
  -v /web-pub/production/uploads:/web-pub/uploads \
  skippit/back:latest
```

Staging uses `SPRING_PROFILES_ACTIVE=stag`, port 8081 and `/web-pub/staging`.
A new destination needs no profile: put every value in the env file.

Logs go to standard output; read them with `docker logs <container>`.
