# Portable background work and email

Status: proposed. Branch: `refactor/portable-background-work`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

Nausys Quartz execution lives in Spring's web process. The reviewed production profile disables it; the implemented interval differs from the scheduling log text. Email uses asynchronous in-process SMTP delivery. Sleeping/restarted web processes cannot guarantee completion of either kind of work.

## Required discovery and decisions

Inventory every scheduled/asynchronous call, its duration, persisted progress, and user-visible failure behavior. Confirm intended synchronization cadence and whether jobs are enabled in each environment. Define acceptable retry, duplicate, and delivery behavior for each task, especially transactional email. Do not enable disabled synchronization as part of this refactor.

## Work

1. Expose synchronization as a defined task runnable separately using the same backend image, with an explicit exit status. Keep task logic independent of a specific scheduler and web traffic.
2. Make the task safe to retry where required and prevent overlapping executions through a persistent coordination mechanism if scheduler guarantees are insufficient. Define interrupted-run recovery.
3. Keep deployment scheduling outside the web process; provide one reference scheduler configuration and a manual invocation. Do not add a broker or permanent worker without evidence it is needed.
4. Separate email composition from delivery through a small interface. Keep SMTP as a supported option; select an HTTPS delivery provider only when a target deployment requires one.
5. If email must survive process termination, implement durable pending delivery using PostgreSQL and a separate worker invocation. Record retry/error state and define duplicate handling; external email delivery cannot be assumed exactly once. Confirm this scope before implementing it.
6. Document task timeout, resources, credentials, schedule/timezone, recovery, and operational status inspection.

## Acceptance

- Invoke synchronization manually and through the reference scheduler against approved test data; verify results and exit status.
- Interrupt and retry a job and attempt overlap; verify the agreed recovery/no-duplicate behavior.
- Stop the web process and demonstrate independently triggered work still runs.
- Send representative email through approved test delivery endpoints; exercise provider failure and any agreed durable retry path.
- Verify jobs disabled by configuration remain disabled.

## Rollback

Disable the new scheduler before restoring the previous execution mode. Reconcile pending work before enabling a replacement executor to avoid duplicate jobs/email.
