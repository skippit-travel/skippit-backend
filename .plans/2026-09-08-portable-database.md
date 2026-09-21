# Portable database

Status: proposed. Branch: `refactor/portable-database`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

Production assumes PostgreSQL on the Docker host. Development already has containerized PostgreSQL. Historical SQL is spread across releases and production does not automatically update schema.

## Decisions before implementation

Confirm Flyway and the PostgreSQL versions to support. Identify the authoritative schema using an approved database copy/export; historical scripts alone are not proof of deployed state. Do not combine a major database upgrade with this work without a separate decision.

## Work

1. Establish the current schema and required seed data. Separate destructive maintenance scripts and optional/demo data from installation migrations.
2. Create a reviewed baseline for a fresh database and an explicit adoption procedure for existing matching databases. Do not blindly replay historical scripts or automatically baseline an unknown schema.
3. Track future SQL changes with Flyway. Use schema validation rather than implicit ORM schema mutation in deployed environments.
4. Document managed PostgreSQL connection/encryption settings and connection-pool limits. Provide a Compose database option with a persistent volume, compatible version, and readiness check; no application dependence on containerized PostgreSQL.
5. Document exact dump/restore and migration commands, required privileges, execution order, and backup handling. Define one migration execution path before application traffic is admitted.

## Acceptance

- Initialize an empty isolated database and exercise representative account, search, and booking data access.
- Adopt a restored existing database copy; verify row counts/representative records and sequence behavior, and rerun migrations without unintended changes.
- Test an intentional migration failure and document recovery. Restore a backup into a separate instance and exercise the application against it.
- Verify container and external PostgreSQL through configuration changes only. No production access without permission.

## Rollback

Use tested backup restore and the matching application version; do not promise reverse SQL for every schema change. Identify incompatible migrations before release.
