# Portable deployment and verification

Status (2026-11-15): complete. 6a and the hosting follow-up passed on a local VM (target A). In 6b the owner moved production itself onto yeet with its existing data; it serves `skippit.gr` and passed the checks below. Split into two parts with their own branches:

- 6a, image contract: `refactor/portable-image-contract`. Backend code only.
- 6b, verification on real targets: `refactor/portable-deployment-verification`. Runs after 6a and the [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md).

[Umbrella plan](2026-09-08-deployment-portability.md)

## Order

1. 6a makes both images meet the contract below. It is verified locally with Docker.
2. The hosting follow-up builds the single-VM deployment on top of that contract. Its acceptance run is target A below, so the VM is set up and checked once.
3. 6b runs production on yeet with the same images and checks it with real data.

## 6a: image contract

What each image must do, and what already holds today:

| Requirement | Backend | Frontend |
| --- | --- | --- |
| Configurable port | Already: `SERVER_PORT` | Already: `PORT` |
| Logs on standard output | Already: no file appenders | Already |
| Disposable local filesystem | Already since phase 3: uploads go to object storage | Already |
| Health check | **Change**: see below | No new endpoint: probe `GET /favicon.ico` |
| Graceful stop | **Change**: see below | Already: Next stops on SIGTERM |

Backend changes:

- Serve Actuator on a separate management port, `management.server.port: 8081`. Deployments never publish that port, so it stays on the private host or container network. The edge already denies `/actuator` on the public port.
- Expose only the `health` endpoint, without details. Allow it without authentication. Before 6a, the security rules answered 403 to a probe, on either port. The check covers the database, disk space and ping, so a lost database connection shows as unhealthy. The mail check is off: an email provider outage must not mark the backend unhealthy and get it restarted.
- Set `server.shutdown: graceful`. Spring Boot 3.3 stops immediately by default. With this setting, it stops taking new requests and gives running ones up to 30 s (Spring's default) to finish. Chat clients reconnect on their own, as verified in phase 4.
- Probe tools already in the images: `curl` in the backend image, `wget` in the frontend image.

Requirements this puts on every deployment, recorded for the hosting follow-up and target B:

- Backend probe: `curl -fsS http://localhost:8081/actuator/health`. Frontend probe: `wget -qO- http://localhost:3000/favicon.ico`.
- Give the backend at least 35 s to stop before it is killed (Compose `stop_grace_period: 35s`). Docker's default of 10 s would cut the graceful stop short.

Acceptance for 6a, run locally:

- The probe returns 200 on port 8081 and answers `{"status":"UP"}` with no details. Stopping PostgreSQL turns it to 503.
- Port 8080 answers `/actuator/health` with 403 or 404, never with health data.
- `docker stop` during a slow upload lets the upload finish, and the logs show the graceful shutdown.
- Existing backend tests pass.

### 6a verification record (2026-09-24)

Run locally on the backend Docker image built from the 6a branch, against a throwaway PostgreSQL 18 container:

- `docker exec <backend> curl -fsS http://localhost:8081/actuator/health`: `{"status":"UP"}`, exit 0, no details.
- Stopping PostgreSQL: the probe returns 503 `{"status":"DOWN"}`.
- Port 8080 `/actuator/health` and `/actuator`, and port 8081 `/actuator` and `/actuator/env`: 403. Port 8081 `/actuator/health/db`: 404.
- Graceful stop: a request sending its body at 5 KB/s was in flight when `docker stop -t 35` ran at +3 s. It completed normally (its expected 400) at +11.7 s. The container stopped right after, and the logs show "Graceful shutdown complete". Control run with `SERVER_SHUTDOWN=immediate`: the same request was cut off with no response at +4 s.
- `./mvnw -o clean test`: 82 run, 9 skipped (opt-in storage tests), 1 error: `contextLoads`, which needs PostgreSQL on port 5432. Rerun against the throwaway database with `SPRING_DATASOURCE_URL`: passes.

## 6b: production on yeet

### What changed from the original plan

The plan's target B was a disposable deployment on free-tier providers. On 2026-11-15 the owner chose their own yeet server instead, and then production itself instead of a test address. So 6b moved production rather than testing a second disposable target:

- The server that ran the old deployment (Hetzner, 2 vCPUs, 3.8 GB, Ubuntu 26.04) now runs yeet. The old production and staging containers are stopped. The server's own PostgreSQL, with the old production database, and `/web-pub/production/uploads` are untouched as rollback.
- Production runs as three yeet container apps. yeet publishes one port per app and serves its addresses with HTTPS and WebSockets.

| yeet app | Defined in | Services | Addresses |
| --- | --- | --- | --- |
| `skippit-web` | skippit-web `yeet/` | frontend | `skippit.gr`, `www.skippit.gr` |
| `skippit-api` | skippit-back `yeet/` | backend (`prod` profile), PostgreSQL 18 | `api.skippit.gr` |
| `skippit-media` | skippit-hosting `yeet/skippit-media` | MinIO, public `skippit-media` bucket | `media.skippit.gr` |

- Staging is not carried over. Development happens on `main`.
- Email goes through Brevo SMTP. SendGrid retired its free plan, and the old account had no sending credits.
- Images are built from source and uploaded by `yeet deploy`, locally or from each repository's manual **Deploy to yeet** workflow. The old SSH deploy workflows are deleted.
- The independently hosted, managed-service target was not run. The supported-models statement below says what was verified.

### Data migration (2026-11-15)

- Dumped the old production database (read-only) and copied its uploads to the owner's machine (`skippit-hosting/.plans/scratch/production-2026-11-15/`, ignored by git).
- Restored into the `skippit-api` PostgreSQL, ran `adopt-production.sql`, and started the backend once with the Flyway baseline at version 2. Flyway then applied version 3. Counts: 28 users, 66 files, 24 crew, 6 bookings unchanged; 24 products created; every booking points to a product.
- `storage-tool.sh backfill` and `verify`: 66 records, 330 objects, 0 failures. All 330 public URLs answer 200 anonymously, and the bucket holds exactly those 330 keys.
- The old production configuration's Nausys password, Braintree private key and social provider secrets were copied into yeet secrets. New database, storage and JWT secrets were generated.

### Verification record (2026-11-15)

Chromium against `https://skippit.gr`, with throwaway `@example.com` accounts deleted afterwards. All 81 tables matched their pre-check row counts after cleanup, except the Nausys data noted below.

- Registration on the separate API host; refresh cookie `Domain=skippit.gr`, Secure, HttpOnly. Email confirmation, reload restoration, logout with cross-tab logout, password login.
- Password reset by the owner: Brevo delivered the reset email, the link changed the password, and the confirmation email arrived. This needed the forgot-password fix in skippit-web: the page sent the address as a form body, which Spring read as `name%40example.com=`.
- `/actuator`, `/actuator/health`, `/actuator/env`, `/v3/api-docs` and `/swagger-ui/index.html` on `api.skippit.gr`: 403 or 404 with a valid token.
- Upload: five public objects on `media.skippit.gr`, resized by `/_next/image`; migrated photos resize too. Screenshots were inspected.
- Two-user chat over WebSockets and over forced XHR polling. Each delivered both ways, reconnected after `docker restart` of the backend, and delivered the next message once.
- Admin "Sync Now" through `api.skippit.gr`: commons 10.8 s, yachts 32.4 s, below proxy timeouts. `SKIPPIT_NAUSYS_SCHEDULER_ENABLED` is `false`. This imported 109 yachts into production, which had no Nausys data before.
- A second yachts sync fails with `IllegalStateException: Duplicate key` while merging availability dates. This is an application bug, not caused by the move; it is not fixed here.
- Memory: backend idle about 470 MiB. A 7.8 MB, 24-megapixel JPEG peaked at 873 MiB. The kernel killed the backend at 512 MB and at 768 MB, so it has 1 GB with `-XX:MaxRAMPercentage=50`. Frontend peaked at 83 MiB, PostgreSQL 77 MiB, MinIO 86 MiB. Database 29 MB after the sync; storage 75 MB.
- The deploy workflow's steps (`docker compose build` from a clean checkout, `yeet login` with a token, `yeet deploy`) ran locally for both apps and production stayed healthy.

Not verified: an iOS Safari check, social logins (secrets restored, never exercised), redirects for bookmarked old `/images/...` links, and the workflows on GitHub (they need a yeet npm release with container apps; 0.1.0-rc.4 predates them).

### Supported deployment models

- x86-64 Docker hosts: verified on a local VM with Ansible (target A) and on yeet (production).
- One backend instance with persistent connections for chat.
- PostgreSQL 18 reachable by JDBC, any S3-compatible storage with a public bucket address, any SMTP server. All are configuration; the frontend image needs a rebuild only when the public storage host changes.
- Not verified: managed PostgreSQL with TLS, third-party S3 providers, platform edges, serverless.

### yeet gap found

A container app's first deploy cannot receive secrets: `yeet secret set` needs an existing app, and a first deploy that fails releases the name. Each app was created by deploying a placeholder first. The skippit-back README records the workaround.

### Rollback

- Code: `yeet rollback` in the app's folder.
- Data: yeet's nightly volume copies; restore `skippit-api` and `skippit-media` to the same date. The old deployment can still be started with the stopped containers, the server's PostgreSQL and `/web-pub/production/uploads`, losing everything written since 2026-11-15.

## Plan review record

Aligned with phase 4 and the hosting follow-up on 2026-09-23 after independent review. On 2026-09-24, split into 6a and 6b and resolved the open decisions: targets, data use, architecture, image publishing, health and shutdown design, and the operator-instruction split. Checked against the code: Spring Boot 3.3.1 without graceful shutdown, Actuator health behind authentication, and x86-64-only CI builds. No target was provisioned or tested.

On 2026-11-15, 6b was rewritten after the owner moved production onto yeet instead of a disposable target B.
