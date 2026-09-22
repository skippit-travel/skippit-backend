# Phase 3a: Local development without Nginx or certificates

Status: implementation in progress; approved 2026-09-22. Live acceptance pending.
Implementation branch: `refactor/http-local-development`, from the updated
`refactor/deployment-portability` parent after phase 3 merges.

[Overview](2026-09-08-deployment-portability.md) ·
[Frontend counterpart](../../skippit-web/.plans/2026-09-22-http-local-frontend.md)

## Objective and scope

Run Skippit locally using HTTP and localhost, with no Nginx, custom hostname,
certificate generation, or Node certificate configuration. Spring and Next run
on the host, normally from the developer's IDE. Compose provides PostgreSQL and
MinIO, including the one-shot bucket initializer introduced in phase 3.

This phase follows phase 3 independently; it does not delay or reopen the storage
implementation. It owns local routing and authentication settings. Phase 4 owns
same-origin and split-origin production deployment contracts and broader security
work. Preserve production HTTPS and secure-cookie behavior. No hosting automation,
production callback changes, authentication redesign, or unrelated cleanup.

## Local address contract

| Purpose | Address |
| --- | --- |
| Browser application | `http://localhost:3000` |
| Spring, reached by the development proxy | `http://localhost:8080` |
| S3 API for Spring | `http://localhost:9000` |
| Public media base | `http://localhost:9000/skippit-media` |
| Optional MinIO console | `http://localhost:9001` |

Browser API, authentication, and chat requests use the frontend origin. The
frontend development server forwards `/api`, `/authentication`, `/oauth`, and
`/chat` to Spring, preserving paths, queries, request bodies, cookies, and upgrade
requests. Confirm the actual callback routes during implementation. Images and
documents use backend-provided absolute MinIO URLs directly; they do not pass
through this proxy. Use localhost consistently rather than mixing localhost and
127.0.0.1 in browser URLs and cookies.

## Work

1. Remove Nginx from local Compose and remove its now-unused local configuration,
   certificate mounts, and build files. Retain PostgreSQL/MinIO volume identities,
   bucket name, credentials, public-read initialization, and loopback-bound MinIO
   ports. Do not recreate or delete existing local data to adopt this setup.
2. Update the development configuration template: public media base above,
   localhost application origin, local redirects, allowed HTTP and WebSocket
   origins, and cookie settings. Audit fields that derive URLs from a hostname
   so scheme and port survive. Reuse existing configuration where possible;
   introduce only settings necessary to express the local address contract.
3. Make refresh cookies work over local HTTP and clear them with matching path
   and domain attributes on logout. Prefer host-only local cookies, with HttpOnly
   preserved and appropriate SameSite behavior. Scope any Secure=false setting to
   local development; retain production security defaults and existing protection
   against requests from untrusted sites. Do not broaden origin permissions to `*`.
4. Configure local registration/verification/reset links and supported social
   callbacks with the localhost origin. Check each provider's current localhost
   callback rules before implementation. Document exact provider-console steps;
   do not change remote registrations. If a required provider cannot support this
   flow over local HTTP, report the limitation and agree an approach before
   expanding scope. Do not silently restore certificates or disable the flow.
5. Coordinate the frontend proxy and image allowlist through the linked plan.
   Reuse the local contract in phase 4 instead of creating a second cookie or
   callback implementation there.
6. Rewrite local setup instructions around Compose plus host-run Spring/Next.
   Include prerequisites, exact start/stop commands, ports, configuration upgrades,
   and persistence. No hosts-file edit, mkcert, Nginx, or NODE_EXTRA_CA_CERTS should
   be needed. Preserve user secrets when updating existing local files; never
   commit them. Do not remove personal certificates or system trust entries.

## Acceptance

- A fresh local setup starts using documented commands without certificates,
  custom DNS, or Nginx. An existing phase-3 volume retains its media and database
  after changing configuration and restarting. No production build is needed for
  ordinary local startup.
- Through localhost:3000, exercise registration, login, expired-token refresh,
  logout, verification/reset destinations, and available social login/linking.
  Inspect cookie attributes and clearing, redirects, and rejected untrusted
  origins. Record unavailable provider/email checks as unverified, not passed.
- Two users exchange chat messages; verify WebSocket connections, supported
  SockJS HTTP fallback, and reconnection after backend restart.
- Upload every supported media category. Check all image sizes through Next's
  resizer and direct CV/document links. Verify replacement/deletion and media
  persistence after container recreation. Check a screenshot against phase 3.
- Confirm local proxy settings and relaxed local cookie settings do not alter
  production configuration. Run focused checks for changed routing/security logic.
- Use isolated test services with authorization, avoid occupied ports, and stop
  all servers started for verification. Record exact commands, results, and any
  remaining provider limitations in both plans and PRs.

## Rollback

Restore the previous local configuration and matching phase-3 application versions
while retaining the same PostgreSQL/MinIO volumes. Existing certificates may be
reused for that rollback; this phase does not delete them. No data migration or
production cutover is part of this phase.

## Implementation record (2026-09-22)

Based on backend parent `d85913c`; paired frontend branch
`refactor/http-local-frontend` is based on `35090bb`.

Local Compose now contains PostgreSQL, MinIO, and bucket initialization only;
volume names and storage credentials are unchanged. Local configuration uses
HTTP localhost:3000, host-only refresh cookies with SameSite=Lax, and direct
MinIO public URLs. Production cookie defaults retain Secure, HttpOnly and the
existing domain. Email URL construction includes protocol and port. Authentication
and OAuth routes use the configured origin allowlist as API routes already did.
The frontend uses Next development rewrites, including its upgrade handling.

Verification: `timeout 240 ./mvnw -q clean
-Dtest=AccessTokenUtilsTest,EmailFacadeTest,LocalOriginTest test` passed all seven
checks (cookie creation/clearing for local and production, absolute email URLs,
and accepted/rejected origins for API/authentication/OAuth routes).
`docker compose -f dev_setup/docker-compose.yml config --services` passed and
lists only postgresql, minio, and minio-init. `git diff --check` passed.
An initial Maven run without clean failed on stale generated QueryDSL files;
the clean run above passed. No app servers or containers were running at discovery.
Permission to start isolated verification services was requested under the user's
local-environment rules; no services have been started pending that answer.
Provider registrations and personal local configuration/secrets remain untouched.
Google documents HTTP localhost support; X OAuth 1.0a localhost support and
Facebook JavaScript SDK HTTP support remain unverified. See README for sources
and manual setup steps. No production/provider acceptance is claimed.
