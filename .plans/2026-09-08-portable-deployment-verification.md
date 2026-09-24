# Portable deployment and verification

Status: proposed. Branch: `refactor/portable-deployment-verification`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Work

1. Reuse the [phase-4 acceptance matrix](2026-09-08-independent-service-routing.md#acceptance-and-evidence) and its [frontend checks](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md#implementation-and-acceptance) for routing/authentication/chat. Extend that evidence with the full portability checks here rather than define a competing test matrix. The [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) owns reference Compose and Ansible implementation. Verify both a full VM and independently hosted services; neither topology dictates application architecture.
2. Define the image contract: configurable port, standard-output logs, minimal health/readiness endpoints, graceful termination, disposable local filesystem, and measured resource needs. Health endpoints must not expose sensitive configuration.
3. Verify builds for x86-64 and Arm if both are accepted targets, including native frontend dependencies and image processing. Build/publish authorization is separate; use immutable image digests when comparing deployments.
4. Write complete fresh-install, upgrade, migration, backup/restore, and rollback instructions. Include secret injection and operator-owned domain/provider callback settings.
5. Choose two approved isolated deployment targets. At least one should exercise independently hosted data/services rather than only renaming Compose services. Keep backend-specific destination configuration with the backend and frontend-specific configuration with the frontend; VM provisioning belongs in the hosting follow-up.
6. Run the umbrella acceptance flows and record exact image versions, configuration differences, evidence, measured limits, and unresolved failures in .plans/scratch/ (uncommitted).

## Routing evidence carried forward from phase 4

Phase 4 already ran its full matrix locally: three setups × Chromium, Firefox and WebKit ([record](2026-09-08-independent-service-routing.md#implementation-and-verification-2026-09-23)). This phase does not repeat it. On each of the two real targets, recheck in Chromium: registration and login, reload restoration, expired-token refresh, logout, upload with image variants, and two-user chat including a backend restart. Add one real iOS Safari check of login and chat. Check the target's real edge for the ingress rules (backend route roots only, private management paths, WebSocket upgrade, 10 MiB body limit). Provider logins need real registrations; doubles do not count. The [release gate](2026-09-08-independent-service-routing.md#release-gate) applies unchanged.

## Acceptance

- Same application image digests run in both environments; only configuration and data movement differ.
- Fresh installation and restoration of an existing-data copy both pass application flows.
- Registration/authentication, email, media, chat, jobs, and restart persistence are exercised; UI appearance is checked by screenshots.
- Measure cold startup and peak memory, especially image resizing and Nausys synchronization. Compare observed database/storage/traffic needs with current provider allowances before recommending a free tier.
- Time both admin "Sync Now" requests (commons and yachts) on each target against its proxy read timeout, and confirm `SKIPPIT_NAUSYS_SCHEDULER_ENABLED` is unset or `false`. See the [phase 5 checks](2026-09-08-portable-background-work.md#checks-moved-to-phase-6).
- State exactly which deployment models are supported, including persistent connections and single web instance. No claim of universal cloud/serverless compatibility.

## Explicit exclusions and permissions

No production cutover, DNS changes, current service changes, publishing images, Git pushes, or PR creation without separate permission. An implementation failure that expands scope must result in a plan amendment, not unapproved cleanup.

## Rollback

Rehearse restoration into an isolated environment using matching images and data snapshots. Production rollout remains a separately approved operation after verification evidence is reviewed.

## Plan review record

Aligned with phase 4 and the hosting follow-up on 2026-09-23 after independent review. This update adds evidence requirements only; no target was provisioned or tested.
