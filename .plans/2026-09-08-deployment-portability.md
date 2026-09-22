# Deployment portability

Status: proposed; planning only. Implementation requires explicit approval.

## Objective

Move Skippit between compatible hosts without editing application source or rebuilding images for destination-specific settings. Moving data remains an explicit operation. Free hosting is a possible destination, not an architectural requirement.

Target: portable Next.js and Spring images, configurable PostgreSQL and S3-compatible file storage, replaceable email delivery, and explicitly managed background work. Support a single VM, separate container hosts, and managed services through configuration. Split-service hosting is an option, not a requirement; PostgreSQL may be containerized on the same VM or managed externally. Nginx may route traffic and terminate HTTPS but must not implement required application behavior.

## Scope and constraints

- Keep Next.js, Spring Boot, PostgreSQL, and existing product behavior.
- Support one Spring web instance initially. Live chat requires persistent connections; multiple web replicas and a shared chat broker are out of scope.
- No Kubernetes, framework rewrite, or conversion to short-lived functions.
- No provider selection or account provisioning is implied by these plans.
- Do not alter running services, remote databases, or existing uncommitted work without separate permission.
- Plans describe the intended final behavior, not authorization to implement.

## Plan structure

Use this document in skippit-back as the cross-repository index. Each child is an independently approved implementation scope. Backend plans belong here; frontend plans belong in skippit-web. skippit-hosting owns only the follow-up to update automated VM provisioning. Record coordinated commits and prerequisite versions in linked plans.

| Order | Backend plan | Frontend counterpart | Depends on |
| --- | --- | --- | --- |
| 1 | [Runtime configuration](2026-09-08-portable-runtime-configuration.md) | [Runtime configuration](../../skippit-web/.plans/2026-09-08-portable-frontend-configuration.md) | Agree public configuration contract together |
| 2 | [Database](2026-09-08-portable-database.md) | None | 1 for integration |
| 3 | [Object storage](2026-09-08-portable-object-storage.md) | [Media integration](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md) | 1; 2 if schema changes |
| 3a | [HTTP local development](2026-09-22-http-local-development.md) | [HTTP local frontend](../../skippit-web/.plans/2026-09-22-http-local-frontend.md) | 1–3 |
| 4 | [Routing/authentication](2026-09-08-independent-service-routing.md) | [API/auth/chat integration](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md) | 1; 3 for complete media checks |
| 5 | [Background work/email](2026-09-08-portable-background-work.md) | None | 1, 2 |
| 6 | [Portability verification](2026-09-08-portable-deployment-verification.md) | Participate in end-to-end checks | 1–5 |
| Follow-up | [Update VM provisioning](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) | No application changes owned by hosting | Stable application contracts from 1–5; final VM verification after update |

Recommended execution is sequential for one developer. Settle shared contracts before implementing the corresponding backend/frontend changes. Database and storage discovery can proceed independently; background work can follow database work independently of routing. These are task boundaries, not a request to spawn agents.

Phase 4 defines the HTTP localhost and two HTTPS routing fixtures; phase 6 reuses that evidence and adds real independently hosted deployment targets. The verification plan defines the acceptance procedure and portable image contract. The hosting follow-up owns the single-VM deployment definition and Ansible implementation. Finish the VM acceptance checks after that follow-up; no circular implementation dependency is intended.

## Phase status

Phase 3 (object storage and frontend media) merged into both
`refactor/deployment-portability` parents on 2026-09-22:
[backend PR #5](https://github.com/skippit-travel/skippit-backend/pull/5) and
[frontend PR #35](https://github.com/skippit-travel/skippit-web/pull/35).
Local MinIO integration and local verification are complete. Production storage
hostname selection, provider verification, and cutover remain pending; this merge
does not deploy to staging or production.

## Branching

This work does not follow the usual one-branch-per-task flow, because it spans many phases that must land together.

- Each repository has one parent branch, `refactor/deployment-portability`, created from `develop`. It collects the finished phases and is not merged anywhere until the whole portability work is done.
- Each phase gets its own branch from the parent, named `refactor/<child plan slug>`, for example `refactor/portable-database`. Its pull request targets the parent branch and is squash-merged there by the owner. The next phase starts from the updated parent.
- The prefix is `refactor/` on purpose: the build-and-deploy workflows react to pushes on `master`, `develop` and `feature/*`, and to pull requests that target them. Branches under `refactor/` can be pushed and reviewed without triggering a build or a deployment. The consequence is that phase pull requests get no automatic build; local verification recorded in the child plan is the check.
- When every phase is merged into the parent, the owner merges the parent into `develop` and `master`. That first merge deploys with the new workflows, so the server-side env files from the runtime configuration plans must exist before it.

## Decisions

Agreed direction: prioritize portability over minimizing refactoring; standard protocols and runtime configuration; externally stored persistent data.

Confirmed for object storage on 2026-09-22. Details are in the [object storage](2026-09-08-portable-object-storage.md) and [frontend media](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md) plans.

- Generate thumbnail (160), small (320), medium (960), and large (1440) during upload, and backfill existing files.
- Keep today's visibility: public stable URLs, included only in the API responses that include them now.
- Deleting a file row also deletes the stored objects.
- Next's image resizer stays. Storage hostnames are baked into `images.remotePatterns` at frontend build time.

Confirmed for phase 4 during preparation on 2026-09-23: support same-origin
routing and separate HTTPS frontend/backend addresses under one controlled
domain, such as `skippit.gr` and `api.skippit.gr`. Services may use different
hosting providers that support those custom hostnames. Arbitrary unrelated
frontend/backend provider domains are outside this phase. The backend routing
and frontend services plans now specify the cookie/request-protection contract,
callback wiring, actual UI chat reconnection, canonical alias redirects, restricted public ingress, and verification procedure shared with phase 6 and the hosting follow-up.
Application implementation still requires explicit approval; no production or
provider acceptance is implied by completed preparation.

Proposed defaults to confirm when approving the affected child:

- Flyway for tracked SQL migrations.
- Use a separate invocation of the backend image for batch tasks; choose delivery guarantees for email after inspecting callers.

Do not silently resolve a decision that changes existing behavior. Amend the affected plan and obtain agreement before implementing that change.

## First deployment gate for phase 4

The shared cookie default becomes host-only with SameSite=Lax. Existing prod/stag profiles explicitly retain Domain=`skippit.gr` / `stg.skippit.gr`, omitted SameSite, Secure/HttpOnly true, path `/`, and the seven-day refresh lifetime on the first parent deployment. Audit operator env-file precedence so this is not silently overridden. Migration of those environments to host-only cookies or a separate API address is a later separately approved cutover, including legacy-cookie cleanup.

Before an authorized parent merge triggers deployment, matching frontend/backend images and env files, complete authentication/chat routing, canonical alias redirects and certificates, exact canonical origin lists, upload limits and private management ingress must be prepared and verified in an approved environment. The hosting follow-up owns permanent VM configuration; phase 4 owns a disposable test edge so application verification does not wait for provisioning. Completing phase-4 code does not waive this release gate or authorize live changes.

## Completion gate

Deploy the exact same application image digests to two approved isolated environments: one single-VM deployment and one independently hosted service arrangement, with different addresses and data services. No source edits or image rebuilds between them. Verify fresh installation and migration of a copy of existing data, then exercise registration, login/refresh/logout, social callbacks, password reset, uploads and all image variants, authorized document access, chat/reconnection, email, and enabled jobs. Restart application containers and verify persistent data and recoverable work survive.

Measure startup time, peak memory during image processing/synchronization, database size, object storage, and traffic before judging free-tier suitability. Document remaining host requirements and limits. Do not claim production migration or compatibility with an untested provider.

## Rollout

Implement and verify in isolated environments first. Preserve the current deployment until a separately approved cutover. Each data migration needs a rehearsed rollback and a consistent database/file snapshot. Pushing `refactor/` branches and opening phase pull requests is expected. Merging into `develop` or `master`, production cutover, DNS changes and publishing images require separate authorization.
