# Portable object storage

Status: implementation in progress. Branch: `refactor/portable-object-storage-phase-3`.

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

S3 SDK 2.x replaces local upload storage. All variants are generated before the
upload transaction commits. Document responses carry an absolute URL with their
real extension. Flyway V3 persists pending deletions, including cascades; cleanup
runs after commit and an explicit tool retries failures. Failed cleanup can leave
public objects pending retry; the README documents this operational limit.

`scripts/storage-tool.sh` transfers/backfills frozen snapshots and verifies every
object against a SHA-256 manifest. README owns the exact configuration, migration,
old-link cutover, deletion retry, and rollback steps. No provider is selected.

Verification is pending. No production services or data have been touched.
