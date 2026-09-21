# Portable runtime configuration

Status: implemented and verified locally; awaiting review. Branch: `feature/portable-runtime-configuration`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

Spring profiles embed destination settings and default to local. Next.js Docker builds copy a selected environment file, and browser configuration uses build-time NEXT_PUBLIC values. Production logging and database access assume host paths and host.docker.internal.

## Work

1. Inventory settings and consumers without copying credentials into documentation. Define the configuration contract: database, storage, public frontend/API/chat/media addresses, cookies, social callbacks, email, jobs, listening port, and logs. Define which are public and which are secrets.
2. Consolidate Spring deployment settings: shared defaults, non-sensitive profile values per known environment, secrets from the runtime environment; keep useful local defaults separate. Send deployed logs to standard output. Preserve configuration behavior until its owning child changes it.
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

## Decisions taken (2026-09-18, revised 2026-09-21)

- `application.yml` holds plain shared defaults. `application-stag.yml` and `application-prod.yml` hold only the non-sensitive values of those environments (database address and user, mail host, web domain, origins, social app ids). `application-dev.yml` holds non-confidential local values. No file contains a secret.
- Configuration from the environment uses Spring's own names (property in upper case, dots to underscores, dashes removed). There are no custom variable names and no placeholders for them, so an environment variable always wins over any yml value. A new destination runs without a profile and sets everything through the environment.
- Origins, websocket origins and social callbacks default to the web address (`skippit.web.protocol` and `skippit.web.domain`).
- Deploy steps pass the profile name and `--env-file /web-pub/<env>/back.env`, which the operator creates on the server with the secrets. One image `back:<version>` replaces the staging/production pair.
- Logs go to standard output; `LOGGING_FILE_NAME` remains an optional override.
- Removed: `application-heroku.yml`, the unused keystores, `Procfile`, `system.properties`, and the unused `jwk-set-uri` setting (no resource-server dependency exists).
- Fixed while rewriting the production origins: a missing comma had merged `https://www.skippit.gr` and `https://skippitravel.com` into one invalid origin.
- Credential rotation is deferred by the owner's decision: the site has no real users yet. The previously committed secrets remain in git history.

## Configuration contract

`.env.example` lists the variables. Frontend public names are defined in the frontend plan; the Facebook app id must carry the same value in both.

| Area | Properties | Supplied by |
| --- | --- | --- |
| Database | `spring.datasource.url`, `.username` | profile or environment |
| Database password | `spring.datasource.password` | environment (secret, required) |
| Public web address | `skippit.web.protocol`, `skippit.web.domain` | profile or environment |
| Origins | `skippit.security.cors.allowed-origins`, `.allowed-origin-patterns`, `skippit.messaging.websocket.allowed-origins` | default from web address, profile or environment |
| JWT secret | `skippit.security.authentication.jwt.base64-secret` | environment (secret, required) |
| Token validity, cookie flags | `skippit.security.authentication.jwt.*` | shared default |
| Social ids and callbacks | `skippit.security.provider.*.app-id / consumer-id / consumer-key / *callback` | shared default or profile |
| Social secrets | `skippit.security.provider.{facebook.app-secret, twitter.consumer-secret, google.consumer-secret}` | environment (secret, required: the OAuth library refuses empty values at startup) |
| Listening port, logs | `server.port`, `logging.file.name` | shared default or environment |
| File storage | `skippit.paths.upload.docs`, `.images` (object storage plan replaces) | shared default |
| Email | `spring.mail.host`, `.port`, `.username`, `skippit.email.noreply` | shared default or profile |
| Email password | `spring.mail.password` | environment (secret, optional) |
| Payments | `braintree.merchant-id`, `.public-key` shared; `braintree.private-key` | environment (secret, optional) |
| Jobs | `nausys.username`, `skippit.nausys.scheduler.enabled` shared; `nausys.password` | environment (secret, optional) |
| First install | `skippit.initialize.database`, `.dummy` | environment |

## Operator actions before merge

- Create `/web-pub/staging/back.env` and `/web-pub/production/back.env` on the VM from `.env.example` with the secrets of each environment (current values are in git history, last at commit `9f05b9a`). The `/web-pub/<env>/logs` mounts are no longer used; read logs with `docker logs`.
- Developers: copy the new `application-dev.yml` to `application-local.yml` and add their secrets.

## Verification (2026-09-21)

- `docker compose build` produced `skippit/back` locally. Its jar contains `application.yml` and the dev, stag and prod profiles. No keystores, no local profile, no env file, and no secret value; the only passwords are the local dev database and fake mail server defaults.
- The same image ran twice against two throwaway PostgreSQL containers seeded from `dev_setup/postgresql/skippit.sql`, with one row changed in the second database.
  - Container A: `stag` profile plus an env file with the secrets, a database address and `SKIPPIT_SECURITY_CORS_ALLOWEDORIGINS`. It read database A, allowed only the overriding origin (the profile's `https://stg.skippit.gr` got 403), and set the refresh cookie with `Domain=stg.skippit.gr` from the profile. Environment values win over profile values; untouched profile values stay.
  - Container B: no profile, everything from the env file, `SERVER_PORT=9090`. It returned "English (database B)", allowed only `https://two.example.test` (derived from the web domain), and set `Domain=two.example.test`.
  - Both started, so the native names also resolve for the social secrets read through `Environment.getProperty`.
- Logs appeared in `docker logs`; no volume was mounted, so no writable persistent application volume is needed.
- Frontend contract verified together with the frontend plan.
- Throwaway containers, network and temporary files were removed afterwards.

## Outstanding

- Unit tests were not run: the only test is a full context load that needs a database. The image-based run covers context loading.
- The CI workflow still deploys `feature/*` pushes to staging; unchanged and outside this plan. The branch is therefore not pushed until the env files exist on the server or the owner says otherwise.
