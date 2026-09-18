# Portable runtime configuration

Status: implemented and verified locally; awaiting review. Branch: `feature/portable-runtime-configuration`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

Spring profiles embed destination settings and default to local. Next.js Docker builds copy a selected environment file, and browser configuration uses build-time NEXT_PUBLIC values. Production logging and database access assume host paths and host.docker.internal.

## Work

1. Inventory settings and consumers without copying credentials into documentation. Define the configuration contract: database, storage, public frontend/API/chat/media addresses, cookies, social callbacks, email, jobs, listening port, and logs. Define which are public and which are secrets.
2. Consolidate Spring deployment settings into runtime environment configuration; keep useful local defaults separate. Send deployed logs to standard output. Preserve configuration behavior until its owning child changes it.
3. Agree the public configuration names and semantics with the [frontend configuration plan](../../skippit-web/.plans/2026-09-08-portable-frontend-configuration.md). That plan owns Next.js runtime loading, browser consumers, and frontend packaging.
4. Ensure application images contain no environment credential files. Review actual confidential credentials currently in source; record any required rotation as an operator action, never print values.
5. Provide sanitized configuration examples and descriptions of required versus optional values. Route implementation and storage behavior remain in their own plans.

## Acceptance

- Coordinate the frontend runtime check in the linked plan; this backend plan does not own its code changes.
- Run the same backend image with two isolated database/configuration sets and verify the effective destination through an application request.
- Verify secrets are absent from browser configuration and image contents; changing log destination does not require a writable persistent application volume.
- Follow project command constraints: image builds and starting test services require explicit authorization at implementation time. No existing service may be altered.

## Rollback

Keep prior image references and configuration available. No database/file migration in this plan.

## Decisions taken (2026-09-18)

- Destination profile files `application-prod.yml`, `application-stag.yml`, `application-heroku.yml`, the unused keystores, `Procfile` and `system.properties` are removed. `application-dev.yml` keeps non-confidential local defaults and reads secrets from the environment.
- Deploy steps supply configuration with `--env-file /web-pub/<env>/back.env` created by the operator on the server. One image `back:<version>` replaces the staging/production pair.
- Logs go to standard output; `LOGGING_FILE_NAME` remains an optional native override.
- The unused `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` setting was dropped (no resource-server dependency exists).

## Configuration contract

Defined in `src/main/resources/application.yml`; documented with required/optional status in `.env.example`. Names shared with the frontend carry the same value in both images: `SKIPPIT_FACEBOOK_APP_ID`.

| Area | Variables | Secret |
| --- | --- | --- |
| Database | `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_JPA_HIBERNATE_DDL_AUTO` | password |
| Public web address | `SKIPPIT_WEB_PROTOCOL`, `SKIPPIT_WEB_DOMAIN` | no |
| Origins | `SKIPPIT_CORS_ALLOWED_ORIGINS`, `SKIPPIT_CORS_ALLOWED_ORIGIN_PATTERNS`, `SKIPPIT_WS_ALLOWED_ORIGINS` (default: web address) | no |
| Authentication | `SKIPPIT_JWT_SECRET`, `SKIPPIT_JWT_TOKEN_VALIDITY_SECONDS`, `SKIPPIT_REFRESH_TOKEN_VALIDITY_SECONDS`, `SKIPPIT_REFRESH_COOKIE_SECURE` | JWT secret |
| Listening port / logs | `SERVER_PORT`, `LOGGING_FILE_NAME` (optional) | no |
| File storage | `SKIPPIT_UPLOAD_DOCS_PATH`, `SKIPPIT_UPLOAD_IMAGES_PATH` (object storage plan replaces) | no |
| Email | `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `SKIPPIT_MAIL_SMTP_AUTH`, `SKIPPIT_MAIL_SMTP_STARTTLS`, `SKIPPIT_EMAIL_NOREPLY` | password |
| Social callbacks | `SKIPPIT_FACEBOOK_APP_ID/APP_SECRET/CALLBACK`, `SKIPPIT_TWITTER_CONSUMER_KEY/CONSUMER_SECRET/LOGIN_CALLBACK/LINK_CALLBACK`, `SKIPPIT_GOOGLE_CLIENT_ID/CLIENT_SECRET/LOGIN_CALLBACK/LINK_CALLBACK` (callbacks default to the web address) | secrets |
| Payments | `SKIPPIT_BRAINTREE_MERCHANT_ID/PUBLIC_KEY/PRIVATE_KEY` | private key |
| Jobs | `SKIPPIT_NAUSYS_USERNAME/PASSWORD`, `SKIPPIT_NAUSYS_SCHEDULER_ENABLED` | password |
| First install | `SKIPPIT_INIT_DATABASE`, `SKIPPIT_INIT_DUMMY` | no |

Frontend public names (`SKIPPIT_PUBLIC_API_URL`, `SKIPPIT_PUBLIC_CHAT_URL`, `SKIPPIT_PUBLIC_MEDIA_URL`, ...) are defined in the frontend plan.

## Operator actions before merge

- Rotate every credential that was committed in the removed profile files and in the previous `application-dev.yml`: production and staging database passwords, SendGrid API key, JWT secrets, Facebook app secrets (both apps), Twitter consumer secrets, Google client secrets (both), Braintree private key, Nausys password, and the Heroku database credentials if that database still exists. Values remain in git history (last version at commit `552e4c9`).
- Create `/web-pub/staging/back.env` and `/web-pub/production/back.env` on the VM from `.env.example`, using the non-secret values of the removed profiles (domains, app ids, CORS origins) and the rotated secrets. Container logs now come from `docker logs`; the `/web-pub/<env>/logs` mounts are no longer used.
- Developers: copy the new `application-dev.yml` to `application-local.yml` and fill in their secrets.

## Verification (2026-09-18)

- `./mvnw -DskipTests clean package` succeeds. `docker compose build` produced `skippit/back` locally; its jar contains `application.yml`, `application-dev.yml` and (pending deletion) `application-prod.yml`. No keystores, no local profile, no env files.
- The same image ran twice against two throwaway PostgreSQL containers seeded from `dev_setup/postgresql/skippit.sql`, with one row changed in the second database. Requests confirmed the effective destination per container:
  - `GET /api/commons/languages` returned "English" from container A and "English (database B)" from container B.
  - CORS preflights: A allowed only `https://one.example.test`; B allowed `https://two.example.test` and `https://www.two.example.test` (from `SKIPPIT_CORS_ALLOWED_ORIGINS`) and rejected A's origin with 403.
  - `POST /authentication/revoke` set the refresh cookie with `Domain=one.example.test` and `Domain=two.example.test` respectively.
  - Container B listened on `SERVER_PORT=9090`.
- Logs appeared in `docker logs`; the containers had no `/web-pub` directory and no volume mounted, so no writable persistent application volume is needed.
- Found during verification: the ScribeJava client refuses empty keys, so the Facebook, Twitter and Google key/secret pairs are required for startup. `.env.example` marks them required. Not changed: making social login optional would be a behaviour change.
- Frontend contract verified together with the frontend plan (same variable names, same-origin and separately hosted addresses both representable).
- Throwaway containers, network and temporary files were removed afterwards.

## Outstanding

- `application-prod.yml` still exists in the working tree because it carries an uncommitted local edit; delete it after approval.
- Unit tests were not run: the only test is a full context load that needs a database. The image-based run above covers context loading.
- The CI workflow still deploys `feature/*` pushes to staging; that behaviour is unchanged and outside this plan.

