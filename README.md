# Contents
- [Prerequisites](#prerequisites)
- [Installation instructions](#installation-instructions)
    - [Configurations](#configurations)
    - [Local services](#local-services)
- [Build & Deploy](#build--deploy)
  - [Build with Docker](#build-with-docker)
  - [Deploy with Docker](#deploy-with-docker)


# Prerequisites
- JDK 21
- PostgreSQL 18 (or the PostgreSQL 18 container in `dev_setup`)
- Maven 3 (or you can use the maven wrapper provided)


# Installation instructions

## Configurations

`application.yml` holds the shared defaults. `application-stag.yml` and
`application-prod.yml` hold the non-sensitive values of those environments.
Secrets are never committed: supply them as environment variables using
Spring's own names, which always win over the yml files (see `.env.example`).

For local development:

1. From the backend repository, copy the local configuration if it does not exist:
   ```bash
   cp -n src/main/resources/application-dev.yml src/main/resources/application-local.yml
   ```
   If you already have `application-local.yml`, copy the `skippit.storage` block
   from `application-dev.yml` into its existing `skippit` section. Remove the old
   filesystem upload-path settings. Keep your other local values and secrets.
2. Adjust the database credentials if you are not using the provided PostgreSQL.
3. Add the secrets listed at the top of `application-dev.yml` to
   `application-local.yml`. The JWT secret and the three social secrets are
   required for startup.

## Local services

Run Spring and Next on your host (normally from your IDE), with PostgreSQL,
MinIO, and the HTTPS Nginx proxy in Compose. Install Docker Compose and
[mkcert](https://github.com/FiloSottile/mkcert#installation) first. From the
backend repository:

1. Add `127.0.0.1 local.skippit.com` to `/etc/hosts` if it is not already present.
2. Create a trusted local certificate if you do not already have one:
   ```bash
   mkcert -install
   mkdir -p ~/.ssh/skippit
   mkcert -cert-file ~/.ssh/skippit/local.skippit.com.pem -key-file ~/.ssh/skippit/local.skippit.com-key.pem local.skippit.com
   ```
3. Start the services:
   ```bash
   docker compose -f dev_setup/docker-compose.yml up -d --build
   docker compose -f dev_setup/docker-compose.yml ps -a
   docker compose -f dev_setup/docker-compose.yml logs minio-init
   ```
   `minio-init` should exit with code 0. It creates `skippit-media` and enables
   anonymous downloads. Re-running it preserves existing objects. Nginx waits
   for it to succeed. PostgreSQL and MinIO data persist in named volumes.
4. Run Spring on port 8080 using the `local` profile. In the frontend repository,
   configure `.env.local` as described in its README, then run:
   ```bash
   NODE_EXTRA_CA_CERTS="$(mkcert -CAROOT)/rootCA.pem" yarn dev
   ```
   The extra CA certificate lets Next's server trust local HTTPS when resizing
   images. For an IDE launch, set the same environment variable to the absolute
   `rootCA.pem` path before starting Node.
5. Open `https://local.skippit.com`. Upload a company logo or profile photo and
   check its page. Returned media URLs start with
   `https://local.skippit.com/media/`; Nginx reads them directly from MinIO.
   Next already allows this hostname. No upload directory is needed.

The host-side S3 endpoint is `http://localhost:9000`, region `us-east-1`, bucket
`skippit-media`, access key `skippit-local`, and secret key `skippit-local-secret`.
These are disposable local credentials, also used in `application-dev.yml`.
The MinIO console is at `http://localhost:9001` with the same login. Both MinIO
ports bind only to localhost. This setup is for host-run application servers;
a backend container needs a reachable S3 endpoint instead of `localhost:9000`.

Stop the infrastructure without deleting its data:

```bash
docker compose -f dev_setup/docker-compose.yml down
```

Stop Spring and Next in your IDE or terminal separately. Do not use `down -v`
unless you intend to delete the local database and media. Existing disk uploads
are not imported automatically; use the snapshot transfer procedure below if
those files need to be retained. Old PostgreSQL 12 directories are not used by
this PostgreSQL 18 setup; preserve them until their data is migrated or disposable.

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

Start the services using [Local services](#local-services) above.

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
  skippit/back:latest
```

Staging uses `SPRING_PROFILES_ACTIVE=stag`, port 8081 and `/web-pub/staging`.
A new destination needs no profile: put every value in the env file.

Logs go to standard output; read them with `docker logs <container>`.

## S3-compatible media (phase 3)

Configure `SKIPPIT_STORAGE_ENDPOINT`, `REGION`, `BUCKET`, `ACCESSKEY`, `SECRETKEY`,
`PATHSTYLE`, and `PUBLICURL` as shown in `.env.example`. These are independent of
`SKIPPIT_WEB_DOMAIN`. An empty endpoint uses AWS S3; omitted explicit credentials
use the AWS SDK default credential chain. The bucket must already exist. Grant
the backend PutObject, GetObject, and DeleteObject, and allow anonymous GetObject
on the public delivery endpoint. Bucket policies/CDN setup remain operator work.
The application does not provision buckets or change access policies. Local
Compose provisions its MinIO bucket through the separate `minio-init` service.

Uploads store the processed original plus 160, 320, 960, and 1440 pixel bounding-box
variants before opening a short database transaction to save the row and replace
any previous user photo. Image processing and S3 writes do not occupy a database
transaction or connection. JPEG orientation and PNG-to-JPEG
conversion (white background) preserve the existing processing rules. PNG metadata
rotation remains unchanged from the old implementation. Documents retain their
PDF, DOC, or DOCX bytes and extension. Image DTOs keep their existing URL fields;
document DTOs now include `id`, `filename`, `uploadType`, and an absolute `url`.
Which responses include each file is unchanged. Nausys URLs are unchanged.

Keys retain the three-character directory layout, for example
`images/a/b/c/abc-uuid--320.jpg` and `docs/a/b/c/abc-uuid.docx`.
No upload volume or Nginx missing-size fallback is used. The frontend must allow
the public storage hostname in `next.config.js` before its next build.

Deleting a file queues its filename in `skp_storage_deletion` in the same database
transaction (Flyway V3). ORM deletion, including cascade/orphan deletion, attempts
object cleanup after commit. Storage failures are logged and remain queued; a
successful HTTP deletion means the row was removed, while public objects can
remain accessible until retry succeeds. Inspect with
`SELECT * FROM skp_storage_deletion ORDER BY queued_at;` and retry with the command
below. Direct SQL deletion also queues work but requires that command to drain it.
The drain command locks and commits one filename at a time. Failed files remain
queued while other files continue; any failure gives the command a nonzero exit.
No periodic scheduler is enabled by this phase. Run the drain command after a
restart or outage. Deletes are idempotent; concurrent drainers lock queue rows.

### Snapshot transfer and cutover

Use an approved isolated copy first. The commands below read only explicit
environment variables; they do not load Spring profiles or start the web server.
They require Java 21 and the repository's Maven wrapper. Export the destination
`SPRING_DATASOURCE_URL` (a JDBC URL), `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD`, and the storage variables from `.env.example` in
your shell. Do not commit a filled-in environment file.

1. Stop upload, replacement, and deletion traffic for the entire snapshot/transfer
   window. Take a consistent PostgreSQL snapshot and copy the upload directory
   with its `images/` and `docs/` subdirectories. Keep both immutable. Restore the
   database copy to the destination and apply Flyway migrations through backend
   startup before running the tool. Do not enable user traffic yet.
2. From the backend repository, run:
   ```sh
   timeout 1800 scripts/storage-tool.sh backfill /absolute/snapshot/uploads /absolute/new-manifest.tsv
   timeout 1800 scripts/storage-tool.sh verify /absolute/snapshot/uploads /absolute/verification.tsv
   timeout 300 scripts/storage-tool.sh drain-deletions
   ```
   Each manifest path must be new. Backfill writes deterministic keys and can be
   rerun with another manifest name. It retains original bytes and existing
   variants (accepting old single-dash disk names), generates missing variants,
   reads every object back, and compares bytes. Manifests map file id and upload
   category to source, key, byte count, SHA-256 checksum, and public URL. The tool
   prints record/object counts and fails if any record is missing or mismatched.
   Resolve missing originals from backup; never accept a partial migration.
3. Compare the successful record count to `SELECT count(*) FROM skp_file;`.
   There must be five objects per image and one per document. Verify anonymous
   HTTP access to the manifest URLs and open each upload category in the frontend.
   The tool verifies the authenticated storage API; it cannot establish that a
   CDN or bucket is publicly accessible. Freeze traffic until both checks pass.
4. Rebuild the frontend with all selected storage hosts in `images.remotePatterns`.
   Deploy the matching backend and frontend configuration. Remove the old Nginx
   missing-file fallback. For bookmarked old `/images/...` and `/docs/...` URLs,
   retain an explicit redirect from the old origin to the matching manifest URL
   during transition. Old documents use their actual extension; never force
   `.pdf`. Redirect configuration belongs to the hosting cutover, not application
   runtime. Test bookmarked URLs before retiring the old host.
5. Reopen traffic only after upload, download, variants, deletion, and restart
   checks succeed. Preserve snapshots and manifests until cutover acceptance.

A failed S3 write or database save attempts cleanup of every possible new key.
A failed replacement leaves the previous photo and objects intact. Image processing
finishes before any writes. A process killed before cleanup, or an unavailable object store, can leave
unreferenced objects. Compare bucket keys with the manifest/current file keys and
pending deletions before removing those objects; do not blindly delete a bucket.
Database and S3 operations are not a distributed transaction.

For rollback, stop writes first. Before reverting images/configuration, export all
new stored objects and the current database together; map `--<width>` keys back to
legacy `-<width>` filenames where necessary. Reconcile deletions as well. Restoring
only the pre-cutover upload directory loses new uploads. Restore the matching old
frontend/backend, database, and file snapshot only when losing post-snapshot writes
has been explicitly accepted. Do not drop the deletion queue during an outage.

### Focused verification

Unit checks need no services:

```sh
timeout 240 ./mvnw -q clean -Dtest=MediaProcessorTest test
```

The opt-in integration checks start a Spring server on a random port and expect
**disposable local services**. They insert fixtures and change the test bucket's
public-read policy. From the repository, with Docker available and ports
55433, 19000, and 19001 free, create those services:

```sh
docker run -d --rm --name skippit-phase3-db -e POSTGRES_PASSWORD=phase3-test -e POSTGRES_USER=skippit -e POSTGRES_DB=skippit -p 127.0.0.1:55433:5432 postgres:18-alpine
docker run -d --rm --name skippit-phase3-s3-a -e MINIO_ROOT_USER=phase3test -e MINIO_ROOT_PASSWORD=phase3-test-secret -p 127.0.0.1:19000:9000 minio/minio@sha256:14cea493d9a34af32f524e538b8346cf79f3321eff8e708c1e2960462bd8936e server /data
docker run -d --rm --name skippit-phase3-s3-b -e MINIO_ROOT_USER=phase3test -e MINIO_ROOT_PASSWORD=phase3-test-secret -p 127.0.0.1:19001:9000 minio/minio@sha256:14cea493d9a34af32f524e538b8346cf79f3321eff8e708c1e2960462bd8936e server /data
docker exec skippit-phase3-db pg_isready -U skippit
```

Wait until `pg_isready` reports accepting connections, then run:

```sh
timeout 240 env SKIPPIT_STORAGE_TESTS=true ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test
docker exec skippit-phase3-db createdb -U skippit skippit_b
timeout 240 env SKIPPIT_STORAGE_TESTS=true TEST_STORAGE_ENDPOINT=http://127.0.0.1:19001 TEST_DATABASE_URL=jdbc:postgresql://127.0.0.1:55433/skippit_b ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test
```

To verify previously stored media in a new Spring process before stopping the
services, run:

```sh
timeout 240 env SKIPPIT_STORAGE_TESTS=true TEST_STORAGE_RESTART=true ./mvnw -q clean -Dtest=StorageIntegrationTest#persistedMediaSurvivesBackendRestart test
```

Results are in `target/surefire-reports`. The tests save synthetic media/DTOs in
`.plans/scratch/` for local visual checks. After inspecting results, stop only
these disposable services:

```sh
docker stop skippit-phase3-db skippit-phase3-s3-a skippit-phase3-s3-b
```
