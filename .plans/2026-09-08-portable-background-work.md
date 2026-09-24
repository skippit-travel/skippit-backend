# Portable background work and email

Status: complete 2026-09-24; no code changes. Merged into `refactor/deployment-portability` through [PR #10](https://github.com/skippit-travel/skippit-backend/pull/10).

[Umbrella plan](2026-09-08-deployment-portability.md)

## Outcome

Phase 5 keeps every existing sync and email behavior as it is. The discovery below found no background work that breaks portability when running with today's settings. The only follow-through is a timing check in [phase 6](2026-09-08-portable-deployment-verification.md#acceptance).

## Findings (2026-09-24)

### Nausys synchronization

- **Manual sync is the only sync in use.** The admin home page (`skippit-web/src/pages/admin/index.js`) has two "Sync Now" buttons. They call `POST /api/admin/nausys/sync/{commons|yachts}` (`NausysRest`). The backend runs the whole sync inside that request, then writes a row to `skp_nausys_sync`. The page shows that row as the last sync date.
- **Manual syncs can overlap.** Nothing locks the endpoint, and the button stays clickable while a sync runs. A double-click, or two admins clicking, runs two syncs at once. This is existing behavior and stays unchanged.
- **Automatic sync exists but is off.** The Quartz job (`com.skippit.quartz`) runs inside the web process. Commit `1f9b5a8` (STD-202) enabled it in prod and stag on 2023-05-12. Commit `4e52a1b` (STD-203) added the manual endpoint on 2023-05-27 and disabled the job in the same change. Today `skippit.nausys.scheduler.enabled` is `false` in `application.yml`, and no profile overrides it. skippit-hosting contains no scheduler setting or cron entry for it.
- **No development is needed to switch it on.** Set `skippit.nausys.scheduler.enabled: true`, or `SKIPPIT_NAUSYS_SCHEDULER_ENABLED=true` in the backend environment, then restart. Caveats when enabled:
  - It runs every 10 minutes. The weekly Monday 00:00 trigger is commented out, but the startup log still announces the weekly schedule.
  - Quartz keeps the schedule in memory only. Each backend start fires a full sync immediately.
  - It syncs commons and yachts together. It runs the commons steps one by one instead of calling `syncCommons()`, so it never writes a `COMMONS` row and the admin page's commons date stays stale. It does call `syncYachts()`, so the yachts date updates.
  - It runs only while the web process is awake. A host that idles the app skips runs.
  - `@DisallowConcurrentExecution` prevents overlapping Quartz runs only. A "Sync Now" click can still overlap a scheduled run.

### Email

- `EmailFacade` sends every email synchronously inside the user's request, through `JavaMailSender` over SMTP. Stag and prod use SendGrid on port 587.
- The project has no `@EnableAsync`. The `@Async` method `EmailService.send(SimpleMailMessage)` therefore has no effect, and nothing calls it.
- `EmailService.send` catches delivery failures and prints the stack trace. The caller's request still succeeds. For example, registration logs the user in even if the confirmation email failed.

## Decisions

- Keep the manual sync endpoint and buttons unchanged.
- Keep the Quartz job and its setting unchanged and disabled. Removing it would remove a feature that can be turned on with one setting. Fixing its interval or its commons record is a separate change, only if someone plans to enable it.
- Add no external scheduler, job runner, overlap lock, or email outbox. None is needed for portability while sync stays manual and email stays synchronous. Overlapping manual syncs behave the same on every host.
- Keep SMTP delivery. If an approved target host blocks outbound SMTP, switching `EmailService` to an HTTPS email API becomes its own change. Phase 6 sends real email on both targets, so a blocked port shows up there.
- Leave `EmailService.send(SimpleMailMessage)` in place. Deleting it removes no behavior but brings no portability benefit.

## Checks moved to phase 6

- Time both "Sync Now" requests on each target. The backend answers only when the sync finishes. skippit-hosting's Nginx does not set `proxy_read_timeout`, so the 60 s default applies. A longer sync makes the browser report a failure while the backend keeps syncing. If either sync exceeds the target's proxy timeout, pick one fix before release:
  - Raise the proxy timeout for the admin sync route. This goes into the [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) and into the independent target's edge configuration. No application change.
  - Move the sync off the request, so the endpoint starts it and returns right away. This is a new backend change and reopens this phase for agreement.
- Confirm the backend environment on each target leaves `SKIPPIT_NAUSYS_SCHEDULER_ENABLED` unset or `false`.

## Follow-up outside this refactor

A failed email is lost: nothing retries it, and the user is not told. Durable delivery (a pending-email table plus a retrying sender) would be a new feature. Track it separately if wanted.
