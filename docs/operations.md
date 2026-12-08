# Operations

## Build and deploy

One image serves every environment. The profile selects the non-sensitive
values and the env file supplies the secrets (see `.env.example`).

### Build with Docker

```bash
docker compose build
```

### Run with Docker

```bash
docker run --name skippit-back -d \
  --publish 127.0.0.1:8080:8080 \
  --env-file back.env \
  skippit-backend
```

A new destination needs no profile: put every value in the env file.
Logs go to standard output; read them with `docker logs <container>`.

### Production on yeet

Production runs on [yeet](https://yeet.tourik.dev) as three container apps:

| App | Definition | Address |
| --- | --- | --- |
| `skippit-api` | `yeet/` here: backend and PostgreSQL 18 | `https://api.skippit.gr` |
| `skippit-web` | `yeet/` in skippit-web | `https://skippit.gr`, `https://www.skippit.gr` |
| `skippit-media` | `yeet/skippit-media` in skippit-hosting: MinIO | `https://media.skippit.gr` |

To deploy, run the **Deploy to yeet** workflow from the repository's Actions
tab. It builds the image from the chosen branch and runs `yeet deploy`, with
the `YEET_TOKEN` repository secret. The same from a computer logged in with
`yeet login`:

```bash
cd yeet
docker compose build
yeet deploy
```

The backend runs the `prod` profile. Its secrets are yeet secrets
(`yeet secret set <NAME>`, value on standard input): `POSTGRES_PASSWORD`,
`SKIPPIT_SECURITY_AUTHENTICATION_JWT_BASE64SECRET`, `SKIPPIT_STORAGE_ACCESSKEY`,
`SKIPPIT_STORAGE_SECRETKEY`, `SPRING_MAIL_PASSWORD` (Brevo SMTP key),
`NAUSYS_PASSWORD`, `BRAINTREE_PRIVATEKEY`,
`SKIPPIT_SECURITY_PROVIDER_FACEBOOK_APPSECRET`,
`SKIPPIT_SECURITY_PROVIDER_TWITTER_CONSUMERSECRET` and
`SKIPPIT_SECURITY_PROVIDER_GOOGLE_CONSUMERSECRET`. Spring reads the database
password from `POSTGRES_PASSWORD`, so PostgreSQL and the backend share it.

yeet accepts secrets only for an app that exists, and a first deploy that does
not start releases the name. To create the app again, first deploy a
placeholder service that answers HTTP on port 8080, set the secrets, then
deploy `yeet/`.

The backend gets 1 GB of memory, half of it for the Java heap. Decoding a
24-megapixel upload peaked at 873 MiB; at 768 MB the kernel killed it.

Rollback:

- Code: `yeet rollback` starts an earlier deploy's images and settings. yeet
  keeps the last 10 deploys.
- Data: yeet copies the PostgreSQL and MinIO volumes every night at 02:00 UTC
  and keeps 30 copies. `yeet restore --to <date>` in `yeet/` and in
  skippit-media's folder puts a night's copy back. Restore both apps to the
  same date, so file records and stored objects match.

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
