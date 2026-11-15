# Deployment portability

Status: complete (2026-11-15). Every phase is merged, the parent branches became `main`, and production runs on yeet.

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
| 6a | [Image contract](2026-09-08-portable-deployment-verification.md#6a-image-contract) | None | 1–5 |
| Follow-up | [Update VM provisioning](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) | No application changes owned by hosting | 1–5 and 6a; its acceptance run is 6b's target A |
| 6b | [Verification on real targets](2026-09-08-portable-deployment-verification.md#6b-verification-on-real-targets) | Participate in end-to-end checks | 6a and the hosting follow-up |

Recommended execution is sequential for one developer. Settle shared contracts before implementing the corresponding backend/frontend changes. Database and storage discovery can proceed independently; background work can follow database work independently of routing. These are task boundaries, not a request to spawn agents.

Phase 4 verified routing locally across three setups and three browsers; phase 6 rechecks the key flows on real targets instead of repeating that matrix. The verification plan defines the portable image contract (6a) and the acceptance procedure (6b). The hosting follow-up owns the single-VM deployment definition and Ansible implementation, built on the 6a contract. Its acceptance run doubles as 6b's single-VM target, so no circular dependency exists.

## Phase status

Phase 3 (object storage and frontend media) merged into both
`refactor/deployment-portability` parents on 2026-09-22:
[backend PR #5](https://github.com/skippit-travel/skippit-backend/pull/5) and
[frontend PR #35](https://github.com/skippit-travel/skippit-web/pull/35).
Local MinIO integration and local verification are complete. Production storage
hostname selection, provider verification, and cutover remain pending; this merge
does not deploy to staging or production.

Phase 4 (routing, authentication and chat) merged into both parents on
2026-09-23: [backend PR #9](https://github.com/skippit-travel/skippit-backend/pull/9)
and [frontend PR #39](https://github.com/skippit-travel/skippit-web/pull/39), with
their plan PRs. Verified locally in three setups and three browsers; the
[release gate](2026-09-08-independent-service-routing.md#release-gate) still
applies before the parent reaches `develop`/`master`.

Phase 5 (background work and email) merged into the backend parent on 2026-09-24
through [backend PR #10](https://github.com/skippit-travel/skippit-backend/pull/10),
with no code changes. Its findings and phase-6 checks are in the
[plan](2026-09-08-portable-background-work.md).

## Branching

This work does not follow the usual one-branch-per-task flow, because it spans many phases that must land together.

- Each repository has one parent branch, `refactor/deployment-portability`, created from `develop`. It collects the finished phases and is not merged anywhere until the whole portability work is done.
- Each phase gets its own branch from the parent, named `refactor/<child plan slug>`, for example `refactor/portable-database`. Its pull request targets the parent branch and is squash-merged there by the owner. The next phase starts from the updated parent.
- The prefix is `refactor/` on purpose: the build-and-deploy workflows react to pushes on `master`, `develop` and `feature/*`, and to pull requests that target them. Branches under `refactor/` can be pushed and reviewed without triggering a build or a deployment. The consequence is that phase pull requests get no automatic build; local verification recorded in the child plan is the check.
- When every phase is merged into the parent, the parent becomes the main line. Done on 2026-11-15, as the owner decided: each repository tagged its last pre-portability commit `archive/pre-portability`, renamed `master` to `main`, fast-forwarded `main` to the parent (each phase stays one commit), and deleted `develop` and the parent. `main` is the development branch; there is no staging. Deploys are manual, from the **Deploy to yeet** workflow.

## Decisions

Agreed direction: prioritize portability over minimizing refactoring; standard protocols and runtime configuration; externally stored persistent data.

Confirmed for object storage on 2026-09-22. Details are in the [object storage](2026-09-08-portable-object-storage.md) and [frontend media](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md) plans.

- Generate thumbnail (160), small (320), medium (960), and large (1440) during upload, and backfill existing files.
- Keep today's visibility: public stable URLs, included only in the API responses that include them now.
- Deleting a file row also deletes the stored objects.
- Next's image resizer stays. Storage hostnames are baked into `images.remotePatterns` at frontend build time.

Confirmed for phase 4 on 2026-09-23: support same-origin routing and a separate HTTPS API host under the same domain (`skippit.gr` + `api.skippit.gr`), possibly at different hosting providers. After review, `prod`/`stag` keep their alias origins and current cookie, and no cookie cutover is planned. Details and the release gate are in the [routing plan](2026-09-08-independent-service-routing.md#release-gate).

Confirmed for phase 5 on 2026-09-24: no code changes. Nausys sync stays manual through the admin "Sync Now" buttons. The disabled in-process Quartz job stays available behind its setting. Email stays synchronous SMTP. Phase 6 times the manual syncs. Details are in the [background work plan](2026-09-08-portable-background-work.md).

Decided for phase 6 on 2026-09-24 (owner delegated the choices): split into 6a (image contract) and 6b (real targets). Target A is a disposable local VM with the real backup; target B is free-tier external services with test users only. x86-64 only. Test images go to GHCR under `portability-<commit>` tags. The backend gets a private management port and graceful shutdown. Social logins are not tested in this refactor. The owner actions left are batched at the start of 6b. Details are in the [verification plan](2026-09-08-portable-deployment-verification.md).

Phase 6a and the hosting follow-up merged on 2026-09-24 and 2026-09-28. Phase 6b
moved production onto yeet with its existing data on 2026-11-15; its record is in
the [verification plan](2026-09-08-portable-deployment-verification.md#6b-production-on-yeet).

Do not silently resolve a decision that changes existing behavior. Amend the affected plan and obtain agreement before implementing that change.

## First deployment gate for phase 4

See the [release gate](2026-09-08-independent-service-routing.md#release-gate) in the routing plan. Completing phase-4 code does not authorize live changes.

## Completion gate

Deploy the exact same application image digests to two approved isolated environments: one single-VM deployment and one independently hosted service arrangement, with different addresses and data services. No source edits or image rebuilds between them. Verify fresh installation and migration of a copy of existing data, then exercise registration, login/refresh/logout, password reset, uploads and all image variants, authorized document access, chat/reconnection, email, and enabled jobs. Restart application containers and verify persistent data and recoverable work survive.

Measure startup time, peak memory during image processing/synchronization, database size, object storage, and traffic before judging free-tier suitability. Document remaining host requirements and limits. Do not claim production migration or compatibility with an untested provider.

## Rollout

Implement and verify in isolated environments first. Preserve the current deployment until a separately approved cutover. Each data migration needs a rehearsed rollback and a consistent database/file snapshot. Pushing `refactor/` branches and opening phase pull requests is expected. Merging into `develop` or `master`, production cutover, DNS changes and publishing images require separate authorization.
