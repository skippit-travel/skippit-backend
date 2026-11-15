# Contents
- [Prerequisites](#prerequisites)
- [Installation instructions](#installation-instructions)
    - [Configurations](#configurations)
    - [Local services](#local-services)
- [Build & Deploy](#build--deploy)
  - [Build with Docker](#build-with-docker)
  - [Run with Docker](#run-with-docker)
  - [Production on yeet](#production-on-yeet)
  - [Routing and authentication](#routing-and-authentication)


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

For local development, from this repository:

1. Create your private configuration only if it does not exist:
   ```bash
   cp -n src/main/resources/application-dev.yml src/main/resources/application-local.yml
   ```
2. Add your JWT base64 secret and social provider secrets to that file, using
   the keys listed at the top of `application-dev.yml`. Generate a JWT secret
   with `openssl rand -base64 64`. Never commit the private file.
3. Remove any `allowed-origin-patterns` value (for example
   `https://*.githubpreview.dev`): Spring now refuses to start with one. List
   each exact frontend origin in both `security.cors.allowed-origins` and
   `messaging.websocket.allowed-origins`. For a preview environment, add its
   exact frontend origin, proxy the backend through that frontend and register
   callbacks on it.
4. When upgrading an existing file, keep its secrets and database settings.
   Copy the `storage`, `web`, and `security.cors` blocks from
   `application-dev.yml`. Under `security.authentication.jwt`, copy its
   `refresh-token-cookie` block. Set the Facebook callback to
   `http://localhost:3000`. Remove old explicit Google/Twitter callback URLs
   so the shared defaults use the new origin. Remove old filesystem upload paths.
   Local cookies have no Domain, use Path=/, HttpOnly and SameSite=Lax, and
   are not Secure. Shared production defaults still use Secure cookies.

## Local services

Install Docker with Compose, JDK 21, Node.js and Yarn 4.3.1. Spring and Next run
on your host; Compose runs PostgreSQL and MinIO. No certificates, hosts-file
entry, Nginx, or Node certificate configuration are required.

1. Start infrastructure from this backend directory:
   ```bash
   docker compose -f dev_setup/docker-compose.yml up -d --remove-orphans
   docker compose -f dev_setup/docker-compose.yml ps -a
   docker compose -f dev_setup/docker-compose.yml logs minio-init
   ```
   `minio-init` must exit with code 0. It creates the bucket and enables public
   downloads without deleting objects. `--remove-orphans` removes the old local
   Nginx container when upgrading. Keep the same Compose directory/project name
   to retain the existing PostgreSQL and MinIO volumes. Do not use `down -v`.
2. Start Spring from your IDE with profile `local`, or in a terminal:
   ```bash
   ./mvnw clean spring-boot:run -Dspring-boot.run.profiles=local
   ```
3. From `../skippit-web`, follow its README to create `.env.local`, then run:
   ```bash
   yarn install --immutable
   yarn dev
   ```
4. Open `http://localhost:3000`. Always use localhost, including callbacks;
   switching the browser to 127.0.0.1 changes its cookies and stored login state.
   Next forwards `/api`, `/authentication`, `/oauth`, and `/chat` to Spring at
   `http://localhost:8080`, including WebSocket and SockJS requests.

PostgreSQL uses port 5432. MinIO serves S3 and public media on
`http://localhost:9000`; its console is `http://localhost:9001`. Both MinIO ports
are loopback-bound. The bucket is `skippit-media`, region `us-east-1`, access key
`skippit-local`, secret key `skippit-local-secret`. Returned media URLs start
with `http://localhost:9000/skippit-media/`. Images use Next's resizer; documents
open directly. No media passes through the API proxy.

Stop Spring/Next with Ctrl+C or the IDE stop button. Stop infrastructure with:

```bash
docker compose -f dev_setup/docker-compose.yml down
```

Named volumes preserve database rows and media. Personal certificates and trust
settings can remain installed; remove `NODE_EXTRA_CA_CERTS` from the Next launch
configuration. Existing disk uploads require the snapshot transfer procedure below.

### Local social provider setup

Use separate development registrations; do not change production registrations.
Callback pages belong to Next, which sends the returned credentials to Spring.

- Google: in Google Cloud Console, open **Google Auth Platform → Clients**,
  select your development **Web application** client, add
  `http://localhost:3000/auth/login/google` and
  `http://localhost:3000/auth/link/google` under **Authorized redirect URIs**, and
  save. Under **Audience**, add your test users if the app is in Testing. Copy
  the client ID and secret into the local `google.consumer-id` and
  `google.consumer-secret` settings. Google explicitly permits HTTP localhost
  redirects: https://developers.google.com/identity/protocols/oauth2/web-server.
- X/Twitter: the application uses OAuth 1.0a. In your development app's **User
  authentication settings**, register `/auth/login/twitter` and
  `/auth/link/twitter` at `http://localhost:3000`, if accepted by the console.
  Store its consumer key and secret only in local backend configuration. X
  requires registered callbacks, but its current OAuth 1.0a documentation does
  not establish localhost acceptance. Provider verification remains pending:
  https://docs.x.com/fundamentals/authentication/oauth-1-0a/obtaining-user-access-tokens.
- Facebook: the frontend uses the JavaScript SDK popup, not a Next callback
  page. In a development app, configure the Website Site URL as
  `http://localhost:3000/`, enable JavaScript SDK login and add localhost to its
  allowed domains if supported. Set the same app ID in backend configuration and
  frontend `SKIPPIT_FACEBOOK_APP_ID`; keep the secret only in the backend.
  Meta documentation was rate-limited during this change, so HTTP localhost
  support is unverified: https://developers.facebook.com/docs/facebook-login/web/.

If a provider rejects HTTP localhost, stop and agree a separate approach; do not
switch to 127.0.0.1, restore certificates, or silently disable the provider.
Provider-console registrations and real social authentication are manual checks.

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

For authentication checks, create a local account through **Signup** at
`http://localhost:3000`. To create the legacy development seed accounts, set
`skippit.initialize.database=true` for the first start, then set it back to
`false`. The previously documented `skippit` password failed verification; do
not rely on these seed accounts for login checks:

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
docker run --name skippit-back -d \
  --publish 127.0.0.1:8080:8080 \
  --env-file back.env \
  skippit-backend
```

A new destination needs no profile: put every value in the env file.
Logs go to standard output; read them with `docker logs <container>`.

## Production on yeet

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

## Routing and authentication

The frontend is served from one canonical origin per environment
(`https://skippit.gr`, staging `https://stg.skippit.gr`). Spring is reached
either through that origin or at its own HTTPS address under the same domain
(for example `https://api.skippit.gr`). Frontend settings for each case are in
the frontend README.

**Allowed origins.** `skippit.security.cors.allowed-origins` lists exact
frontend origins, comma separated; chat uses the same list by default. New
deployments list only their canonical origin. `prod` and `stag` also keep their
historical aliases (`www`, `skippitravel.*`) until the edge redirects them.

**Refresh cookie.** The `refresh_token` cookie is HttpOnly with path `/`.

| Configuration | Domain | SameSite | Secure |
| --- | --- | --- | --- |
| Default (new deployments) | omitted (host-only) | Lax | true |
| `dev` (HTTP localhost) | omitted | Lax | false |
| `prod` | `skippit.gr` | omitted | true |
| `stag` | `stg.skippit.gr` | omitted | true |

`prod` and `stag` keep their current cookie; `Domain=skippit.gr` also reaches
`api.skippit.gr`, so it works with a separate API host too. Their env files must
not set `SKIPPIT_SECURITY_AUTHENTICATION_JWT_REFRESHTOKENCOOKIE_*`.

**Request protection.** Every `/authentication/**` request other than GET,
HEAD and OPTIONS needs `X-Skippit-Request: 1` and an allowed Origin. Anything
else gets 403 before a cookie or token changes. Command-line clients send both explicitly:

```bash
curl -i -X POST http://localhost:3000/authentication/token \
  -H 'Content-Type: application/json' -H 'X-Skippit-Request: 1' \
  -H 'Origin: http://localhost:3000' \
  -d '{"username":"user@example.test","password":"...","grant_type":"password","scope":"token"}'
```

`/api/**` accepts only the bearer token; the refresh cookie alone never
authenticates. Chat requires the bearer token in the STOMP CONNECT frame, and
users can subscribe only to their own conversations.

**Edge (reverse proxy) contract.** On a public backend address, forward only
`/api`, `/authentication`, `/oauth` and `/chat` and their `/...` sub-paths;
deny everything else, including `/actuator`, `/management`, `/v3/api-docs`,
`/swagger-ui` and `/error`. Keep Spring's own port private. Preserve paths,
queries, bodies, Origin, Referer, Cookie, Set-Cookie, Authorization, Timezone
and X-Skippit-Request. Support WebSocket upgrade and unbuffered SockJS polling
on `/chat`. Keep the total request body limit at 10 MiB (`client_max_body_size
10M`). Aliases should redirect with 301 to the canonical origin, preserving
path and query; social login started on an alias cannot return to it.
Spring ignores `Host`/`Forwarded` headers (`server.forward-headers-strategy=none`);
links and callbacks always come from configuration.

**Provider registrations.** Callbacks stay on the canonical frontend origin in
both arrangements; nothing is registered on the API address.

- Google web client, authorized redirect URIs:
  `https://skippit.gr/auth/login/google` and `https://skippit.gr/auth/link/google`.
- X/Twitter OAuth 1.0a app callbacks: `https://skippit.gr/auth/login/twitter`
  and `https://skippit.gr/auth/link/twitter`.
- Facebook: the same app ID in frontend and backend, with `https://skippit.gr`
  as the website/domain for the JavaScript SDK popup.

Use the approved test hostname instead of `skippit.gr` for test registrations.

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
