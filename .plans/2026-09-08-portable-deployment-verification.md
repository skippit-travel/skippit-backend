# Portable deployment and verification

Status: proposed. Branch: `refactor/portable-deployment-verification`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Work

1. Define the portable deployment contract and test matrix here. The [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) owns reference Compose and Ansible implementation. Verify both a full VM and independently hosted services; neither topology dictates application architecture.
2. Define the image contract: configurable port, standard-output logs, minimal health/readiness endpoints, graceful termination, disposable local filesystem, and measured resource needs. Health endpoints must not expose sensitive configuration.
3. Verify builds for x86-64 and Arm if both are accepted targets, including native frontend dependencies and image processing. Build/publish authorization is separate; use immutable image digests when comparing deployments.
4. Write complete fresh-install, upgrade, migration, backup/restore, and rollback instructions. Include secret injection and operator-owned domain/provider callback settings.
5. Choose two approved isolated deployment targets. At least one should exercise independently hosted data/services rather than only renaming Compose services. Keep backend-specific destination configuration with the backend and frontend-specific configuration with the frontend; VM provisioning belongs in the hosting follow-up.
6. Run the umbrella acceptance flows and record exact image versions, configuration differences, evidence, measured limits, and unresolved failures in .plans/scratch/ (uncommitted).

## Acceptance

- Same application image digests run in both environments; only configuration and data movement differ.
- Fresh installation and restoration of an existing-data copy both pass application flows.
- Registration/authentication, email, media, chat, jobs, and restart persistence are exercised; UI appearance is checked by screenshots.
- Measure cold startup and peak memory, especially image resizing and Nausys synchronization. Compare observed database/storage/traffic needs with current provider allowances before recommending a free tier.
- State exactly which deployment models are supported, including persistent connections and single web instance. No claim of universal cloud/serverless compatibility.

## Explicit exclusions and permissions

No production cutover, DNS changes, current service changes, publishing images, Git pushes, or PR creation without separate permission. An implementation failure that expands scope must result in a plan amendment, not unapproved cleanup.

## Rollback

Rehearse restoration into an isolated environment using matching images and data snapshots. Production rollout remains a separately approved operation after verification evidence is reviewed.
