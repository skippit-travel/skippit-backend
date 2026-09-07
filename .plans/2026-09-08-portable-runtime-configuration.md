# Portable runtime configuration

Status: proposed. Branch: `portable-runtime-configuration`.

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
