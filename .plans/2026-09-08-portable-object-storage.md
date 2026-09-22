# Portable object storage

Status: merged into `refactor/deployment-portability` on 2026-09-22 via [PR #5](https://github.com/skippit-travel/skippit-backend/pull/5). Implemented and verified locally; provider cutover remains pending.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

UploadFilesystem services write originals and variants to local disk. TransformFile derives image addresses from the application domain. Nginx serves files and delegates missing variants to Spring. Moving only upload writes would break reads and existing media.

## Decisions (2026-09-22)

- Generate thumbnail (160), small (320), medium (960), and large (1440) during upload, and keep the original. Backfill those sizes for existing files. A size is no longer created on first request, and Nginx no longer calls Spring when a file is missing.
- Keep today's visibility. Every object is publicly readable at a stable URL for as long as the row exists. The API includes each URL only where it does now: gallery photos, user photos, and company logos on public pages; qualification photos on the owner's listing; identity cards on the admin listing; the CV as a direct document link on the public skipper profile. Nausys yacht pictures stay external URLs and are not stored here.
- Deleting the database row also deletes the original and every size from storage. Today those files stay on disk after the row is gone.
- A failed object write must not leave an upload that looks available.

The frontend keeps Next's image resizer. Each storage hostname is added to `images.remotePatterns` and baked in when that frontend image is built. See [frontend media integration](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md).

## Work

1. Inventory upload types, formats, variant naming, URL consumers, and delete behavior. Preserve existing rotation/conversion behavior.
2. Introduce only the storage operations actually needed, backed by an S3 client with configurable endpoint, region, bucket, credentials, and addressing mode where required. Separate object keys from the public delivery URL.
3. Store originals and the four generated sizes externally. Remove dependence on local persistent files and the Nginx missing-file fallback. Temporary processing files, if needed, must be disposable.
4. Return the stable public object URL from the backend. Coordinate [frontend media integration](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md) so consumers and the baked image-host list use that URL.
5. If the object write fails, the upload must not look successful. Deleting a row deletes the original and every size.
6. Supply a repeatable file transfer/backfill procedure with counts/checksums and a mapping from existing records to objects. Generate any missing size during backfill. Account for missing originals and old URLs. Define a consistent snapshot/cutover procedure.

## Acceptance

- Exercise every supported upload category, orientation/conversion, all four sizes, the current document links, and delete. After delete, the row and the objects are gone.
- Restart Spring with no upload volume; uploaded files remain available.
- Run the backend against two approved S3-compatible endpoints by changing configuration only. The frontend image under test must have been built with both public hostnames in `images.remotePatterns`. Verify any used addressing behavior on both.
- Migrate a representative existing file set and verify records, counts/checksums, old-link handling, and UI screenshots for images.
- Exercise a failed object write and verify the upload does not appear available.

## Rollback

Retain source files and a database snapshot until acceptance. Define how writes during cutover are captured before switching back; retaining old files alone does not protect new uploads.

## Implementation (2026-09-22)

Started from parent commit `82e362a` (includes database phase 2). Frontend counterpart:
`refactor/portable-frontend-media-phase-3`, based on `6267a34`. Both PRs target
`refactor/deployment-portability` and must be deployed together.

S3 SDK 2.x replaces local upload storage. Image processing and all S3 writes finish
before a short database transaction saves the row and replaces the previous photo.
Write/save failures clean up new objects without removing the previous photo. Document responses carry an absolute URL with their
real extension. Flyway V3 persists pending deletions, including cascades; cleanup
runs after commit and an explicit tool retries failures, committing each filename
independently and continuing past failed rows. Failed cleanup can leave
public objects pending retry; the README documents this operational limit.

`scripts/storage-tool.sh` transfers/backfills frozen snapshots and verifies every
object against a SHA-256 manifest. README owns the exact configuration, migration,
old-link cutover, deletion retry, and rollback steps. No provider is selected.

PR: https://github.com/skippit-travel/skippit-backend/pull/5. Implementation and tests
are committed through `a68635e`; frontend implementation is `785dd0f` in PR #35.

Media URL configuration is an immutable instance passed explicitly through the
response transforms, including nested user/product/booking/chat media. Tests cannot
replace another context's URL base. The single S3 implementation is injected directly.
Logo removal clears the company reference and relies on orphan removal. Unused file
delete overrides, the id-only upload deletion method, and the obsolete size lookup
are removed; owner-restricted deletion still deletes file rows.

## Verification (2026-09-22)

- `timeout 240 env SKIPPIT_STORAGE_TESTS=true ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test`:
  Latest run: 12 processor/DTO tests and 8 integration tests passed (20 total;
  the separately invoked restart check is excluded from the ordinary run). Real authenticated HTTP
  uploads covered CV, user photo, gallery, company logo, qualification, and identity
  card. All returned originals/variants downloaded anonymously. PDF/DOC/DOCX bytes
  and URL extensions, JPEG rotation, PNG white-background conversion, ownership,
  failed-write rollback/cleanup, cascade deletion, deletion rollback, and retry
  after a simulated outage were checked. Identity-card status stayed HIDDEN.
  Added real logo DELETE coverage; it removes the reference, row, and objects.
  A database constraint failure after all S3 writes preserved the old photo and
  removed new objects. Processing and writes asserted no active transaction or
  bound database connection. A bad deletion row between two valid rows remained
  queued while both valid rows committed. Independent URL instances retained
  their own bases.
- Repeated the same tests with `TEST_STORAGE_ENDPOINT=http://127.0.0.1:19001`
  and `TEST_DATABASE_URL=jdbc:postgresql://127.0.0.1:55433/skippit_b`: the initial
  15-test suite passed. The latest focused fixes ran on the first endpoint.
  Both endpoints were isolated MinIO instances using path-style addressing.
  This does not claim a second provider or virtual-host addressing was tested.
- `timeout 240 env SKIPPIT_STORAGE_TESTS=true TEST_STORAGE_RESTART=true ./mvnw -q clean -Dtest=StorageIntegrationTest#persistedMediaSurvivesBackendRestart test`:
  passed in a fresh Spring process against the first persisted data set. No upload
  volume was configured; stored originals and variants remained readable.
- Backfilled a frozen synthetic snapshot (7 records, 31 objects) into a separate
  bucket on the second endpoint. Kept some legacy single-dash variants and removed
  others to exercise generation. Backfill, verification in a fresh JVM, and repeat
  backfill produced identical manifests; all 31 URLs passed anonymous HTTP reads.
  An empty source snapshot failed with every missing original reported. Explicit
  deletion-queue draining succeeded. Commands/configuration are in README.
- Frontend component screenshots were compared with the parent implementation.
  Original storage URLs rendered pixel-identically; migrated originals/variants
  also loaded through Next's image resizer and direct document links worked.
- Backend compile passes. Maven's pre-existing obsolete APT processor diagnostic
  remains; clean builds complete successfully. The new SDK uses its JDK HTTP
  adapter to avoid the Apache HTTP version conflict with Spring Boot 3.3.1.

## Remaining acceptance at provider cutover

No real storage hostname/provider, production snapshot, production migration,
old-origin redirect, or external Nausys download was tested. The owner will add
selected storage hosts to the frontend allowlist and rebuild later. These local
checks used a fixture-only allowlist for the isolated endpoints, not a production
frontend image. Provider/CDN permissions, chosen addressing mode, old bookmarks,
and a representative real-data rehearsal remain required before deployment.
No production services or data have been touched. Temporary test services were
stopped after verification. The README records outage and interrupted-upload
cleanup limits; public deletion can be delayed while its persisted retry is pending.

## Local Compose media integration

Local Compose runs persistent MinIO and an idempotent bucket initializer. The
initializer creates `skippit-media` and permits anonymous downloads before Nginx
starts. Nginx serves `/media/` from that bucket under the existing HTTPS
`local.skippit.com` origin. Host-run Spring uses localhost:9000; development
credentials and matching storage values live in the local configuration template.
Remove legacy upload mounts and disk/fallback routes. Existing local configuration
files are updated manually without replacing their secrets. Document certificate
trust for Next, setup, persistence, and shutdown. Production storage selection is
unchanged. Both MinIO images are pinned by digest; registry pulls succeeded.

Verified in a separate Compose project with fresh volumes, isolated ports, and a
temporary TLS certificate. A scratch copy of the existing integration fixture
loaded `application-dev.yml` storage values, overriding only the S3 port; it did
not create the bucket or its policy. Eight integration tests passed (the optional
restart test was skipped), including real HTTP uploads for all six categories,
anonymous HTTPS downloads, logo deletion, and cleanup failures. The upload test
was rerun to refresh browser fixtures after replacement tests removed old media.
Anonymous PUT returned 403. Nginx configuration validation passed.

Compose down/up without deleting volumes reran initialization successfully.
The fresh-JVM persisted-media check passed after container recreation, comparing
all stored objects to public downloads. Next used the committed image allowlist:
eight images resized successfully, the CV returned 200, and there were no browser
page errors. Screenshot `.plans/scratch/media-local-compose.png` in the frontend
matches the prior product UI; only the development indicator differs. Test logs
and the adapted fixture are under `.plans/scratch/local-compose/`. All task-started
services and isolated volumes were removed; unrelated services were untouched.
