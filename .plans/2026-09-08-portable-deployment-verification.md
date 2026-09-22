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

Phase 4 owns a complete disposable test edge and three setups: HTTP localhost through Next, HTTPS same-origin routing at `app.phase4.test`, and HTTPS frontend/API subdomains at `app.phase4.test` and `api.phase4.test`. Record the paired image digests and reuse the same digests between its two HTTPS setups. These local fixtures establish application routing behavior; they do not replace this phase's two approved deployment targets, including genuinely independently hosted services/data.

Carry forward canonical frontend/alias redirects before HTML, canonical-only HTTP/chat allowlists, the exact backend route roots and descendants, Origin/cookie/header preservation including Timezone, the authentication request marker, WebSocket upgrades, SockJS polling, the 10 MiB total request-body limit, and private management/documentation endpoints with no direct public backend bypass. Qualify hosting targets for long-lived chat as well as HTTPS/custom hostnames. Use phase 4's cookie/CORS/chat checks in Chromium, Firefox and Playwright WebKit and report real iOS Safari separately. Hosted tracking-prevention behavior must be checked on actual approved destinations; local subdomains do not prove it.

Include delayed initial authentication restoration with chat already mounted, cross-tab logout with an in-flight refresh, actual UI reconnection after restart, both Timezone callers, and redirect rejection across all login flows. Preserve the distinction between provider-service doubles and real Google/Twitter/Facebook checks.

Verify the release transition separately from a fresh installation: shared portable defaults omit cookie Domain and use SameSite=Lax, while first deployment of the existing prod/stag profiles retains their explicit old Domain values and omitted SameSite. Check env-file precedence before a deployment-triggering parent merge. Canonical redirects, certificates, complete routing and restricted ingress are required before that merge. Host-only conversion of existing deployments and duplicate-cookie cleanup require a separately approved cutover; this plan does not authorize it.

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

## Plan review record

Aligned with phase 4 and the hosting follow-up on 2026-09-23 after independent review. This update adds evidence requirements only; no target was provisioned or tested.
