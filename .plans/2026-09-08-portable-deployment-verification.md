# Portable deployment and verification

Status (2026-11-15): 6a complete; hosting merged and target-A snapshot checks passed. Target B providers chosen; waiting on owner sign-ups. Target B and final cross-target acceptance have not run. Split into two parts with their own branches:

- 6a, image contract: `refactor/portable-image-contract`. Backend code only.
- 6b, verification on real targets: `refactor/portable-deployment-verification`. Runs after 6a and the [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md).

[Umbrella plan](2026-09-08-deployment-portability.md)

## Order

1. 6a makes both images meet the contract below. It is verified locally with Docker.
2. The hosting follow-up builds the single-VM deployment on top of that contract. Its acceptance run is target A below, so the VM is set up and checked once.
3. 6b deploys the same image digests to target B and runs the acceptance flows on both targets.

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

## 6b: verification on real targets

### Readiness handoff (2026-09-29)

The hosting prerequisite is implemented in [hosting PR #3](https://github.com/skippit-travel/skippit-hosting/pull/3).
Fresh and repeat provisioning, authentication, chat/reconnection, routing,
health/recovery and reboot checks passed on target A. The local development
snapshot now also passes restore, restored-account login/settings/reload and
all 10 public media-object comparisons on that VM. Detailed evidence is in the
hosting plan. The dump is no longer a missing prerequisite.

The first 6b step is provider selection for target B. Select both targets' storage
addresses, include them in the frontend image allowlist and build the shared
image once. The current frontend rejects target A's storage address during image
resizing, so complete media acceptance remains open. Then deploy target B and
run the remaining cross-target flows, timing/resource measurements, real email
and iOS check. Hosting PR #3 and snapshot-source PR #13 are merged into the
parent branches; no production rollout has occurred.

### Targets

- **Target A, single VM**: a disposable local VM, built by the hosting follow-up's Ansible (its inventories already target Vagrant). PostgreSQL runs in a container on the VM. Object storage is MinIO running outside the VM, so storage is still reached over the network. Email goes to Mailpit, a local mail catcher. This target needs no account, domain or money.
- **Target B, independently hosted services**: frontend, backend, PostgreSQL and object storage at external providers, on free tiers only. The frontend runs at `portability-test.skippit.gr` and the API at `api.portability-test.skippit.gr`. That uses the split-origin mode from phase 4, and the two hosts stay same-site, so the refresh cookie works. Provider hostnames such as `*.onrender.com` would not work, because each one is a separate site.
- Target B's providers are chosen at the start of 6b by comparing current free tiers. They must run x86-64, support WebSocket connections that stay open, allow outbound SMTP, and allow custom domains with HTTPS. The object storage provider should also be a candidate for production storage, which phase 3 left open.

### Target B providers (chosen 2026-11-15)

| Part | Provider | Free allowance that matters | Why |
| --- | --- | --- | --- |
| Frontend and backend | Northflank Developer Sandbox | 2 always-on services, custom domains with TLS, private ports | The only free container host found that never sleeps and does not block SMTP in its published terms |
| PostgreSQL | Neon Free | PostgreSQL 18, 1 GB per project, 100 compute-hours a month | Keeps the database at a separate provider, as production may do |
| Object storage | Cloudflare R2 | 10 GB, no egress fees, public `r2.dev` address | Strongest production candidate: S3 API without ACLs (the backend sets none) and free egress |

Rejected: Render (free services block SMTP ports since 2025-09), Koyeb (no free compute for new accounts, $29 hold), Railway (no custom domain on Free), Fly.io and Heroku (no free tier), Backblaze B2 (works, but egress and custom-domain story are weaker than R2 for production).

Known risks, each measured instead of assumed:

- Memory. A free Northflank service is reported to cap at 512 MB. Target A saw the backend at 531 MiB with the JVM's default heap sizing on a larger VM. Target B sets `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=70` (configuration only) and measures upload resizing and both Nausys syncs. If the backend is killed for memory, the fallback is Google Cloud Run with 1 GiB, which needs a billing account; that switch is an owner decision.
- SMTP. Northflank publishes no SMTP block. If port 587 is blocked, SendGrid also listens on 2525 (`SPRING_MAIL_PORT=2525`).
- Edge limits. Northflank does not publish its WebSocket idle timeout or body limit. The routing checks measure both; a body limit below 10 MiB or a WebSocket cut faster than socket.io reconnects counts as a failure.
- Neon suspends after 5 idle minutes and this cannot be disabled on Free. The backend health probe keeps it awake, so the 100 compute-hours last about 16 days at 0.25 CU. Tear down within that window.
- `r2.dev` is rate-limited and not for production. A production custom storage host on R2 requires the `skippit.gr` zone at Cloudflare; that is a production decision outside this plan.
- The GHCR packages are private, so Northflank pulls with a token limited to `read:packages`.

Frontend allowlist for the shared image: target A `http://192.168.56.1:9000/skippit-media/**` and target B's `https://pub-<id>.r2.dev/**` once the bucket exists. Next 15.1 does not block private addresses in the resizer, so target A's address works.

### Checks that only target B covers

These need a public HTTPS address, so they run on target B only:

- Real email delivery through SendGrid with a separate test key, sent only to the owner's own address.
- One real iOS Safari check of login and chat.

Google, Facebook and Twitter logins are out of scope for this refactor (owner decision, 2026-09-24). They are not tested on either target, and the verification record lists them as unverified.

### Data

- Target A restores a database and matching media snapshot kept inside the Skippit workspace. On 2026-09-29 the owner authorized taking these from local development PostgreSQL; the captured snapshot is in `skippit-hosting/.plans/scratch/local-dev-2026-09-29/` relative to the workspace. It is already migrated and needs no historical adoption SQL or Flyway baseline override. The old `~/backup/2026-09-21-portability/` path belongs to the server, not this machine. Historical adoption evidence remains in the database plan. All real user data stays on the owner's machine.
- Target B starts from a fresh install with test users only. Real user data never goes to a third-party test provider.

### Images

Build both images locally, once, for x86-64. Push them to the existing GHCR packages under a `portability-<commit>` tag, never a version tag or `latest`. Both targets pull them by digest. Arm images are out of scope; the supported-models statement says so.

### Routing evidence carried forward from phase 4

Phase 4 already ran its full matrix locally: three setups × Chromium, Firefox and WebKit ([record](2026-09-08-independent-service-routing.md#implementation-and-verification-2026-09-23)). This phase does not repeat it. On each target, recheck in Chromium: registration and login, reload restoration, expired-token refresh, logout, upload with image variants, and two-user chat including a backend restart. Check the target's real edge for the ingress rules (backend route roots only, private management paths and port, WebSocket upgrade, 10 MiB body limit). The [release gate](2026-09-08-independent-service-routing.md#release-gate) applies unchanged.

### Acceptance

- Same image digests run on both targets; only configuration and data differ.
- Fresh installation (target B) and restoration of the existing-data copy (target A) both pass the application flows.
- Registration/authentication, email, media, chat, jobs and restart persistence are exercised; UI appearance is checked by screenshots.
- Measure cold startup and peak memory, especially image resizing and Nausys synchronization. Compare observed database, storage and traffic needs with the chosen providers' free allowances.
- Time both admin "Sync Now" requests (commons and yachts) on each target against its proxy read timeout, and confirm `SKIPPIT_NAUSYS_SCHEDULER_ENABLED` is unset or `false`. See the [phase 5 checks](2026-09-08-portable-background-work.md#checks-moved-to-phase-6).
- State exactly which deployment models are supported: x86-64, persistent connections, one backend instance. No claim of universal cloud or serverless compatibility.
- Record image digests, configuration differences, measurements and failures in `.plans/scratch/`, then summarize them in a verification record in this plan.

### Operator instructions

- Each application repository's README documents its image: environment variables and secrets, ports, health probe, stop grace period, and for the backend, Flyway migrations and PostgreSQL backup/restore.
- A short guide in this repository covers rollback across both images: redeploy the previous digests and restore the matching database and bucket snapshot. It also lists the social-provider callback URLs an operator must register per domain.
- VM-specific setup, upgrade and restore steps belong to the hosting follow-up.

## Owner actions for 6b

Everything else in this plan is decided. State as of 2026-09-24; the 6b session asks only about the open items and pings the owner for the pending ones.

| # | Action | State |
| --- | --- | --- |
| 1 | Push `portability-<commit>` test tags to the GHCR packages; operate the two disposable test targets | Approved. The local `gh` login has `write:packages`. |
| 2 | Create free accounts at the providers proposed for target B and share deploy tokens scoped to the test project | Requested 2026-11-15: Northflank, Neon, Cloudflare R2, GHCR read token. |
| 3 | Add the two DNS records in the Hetzner DNS console (dns.hetzner.com), where `skippit.gr` is managed | Agreed. Give the owner the exact record values once target B's addresses exist. |
| 4 | Create a separate SendGrid API key limited to Mail Send for target B; delete it after testing | Requested 2026-11-15 with action 2. The production key stays untouched. |
| 5 | iOS Safari login and chat check on a phone (about 5 minutes; exact steps provided then) | Agreed. |

## Explicit exclusions and permissions

No production cutover, production DNS changes, current service changes, or version-tagged image publishing. Branches, pushes and phase PRs follow the umbrella's [branching](2026-09-08-deployment-portability.md#branching) rules. An implementation failure that expands scope must result in a plan amendment, not unapproved cleanup. Tear down both test targets and remove their DNS records after the evidence is reviewed.

## Rollback

Rehearse restoration on target A using matching images and data snapshots. Production rollout remains a separately approved operation after verification evidence is reviewed.

## Plan review record

Aligned with phase 4 and the hosting follow-up on 2026-09-23 after independent review. On 2026-09-24, split into 6a and 6b and resolved the open decisions: targets, data use, architecture, image publishing, health and shutdown design, and the operator-instruction split. Checked against the code: Spring Boot 3.3.1 without graceful shutdown, Actuator health behind authentication, and x86-64-only CI builds. No target was provisioned or tested.
