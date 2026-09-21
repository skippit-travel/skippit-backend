# Portable object storage

Status: proposed. Branch: `refactor/portable-object-storage`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

UploadFilesystem services write originals and variants to local disk. TransformFile derives image addresses from the application domain. Nginx serves files and delegates missing variants to Spring. Moving only upload writes would break reads and existing media.

## Decisions before implementation

Confirm eager generation of existing image sizes versus retaining on-demand generation. Inspect document use and establish the intended public/private access rules. Preserve current delete/retention semantics unless a change is explicitly agreed.

## Work

1. Inventory upload types, formats, variant naming, URL consumers, and delete behavior. Preserve existing rotation/conversion behavior.
2. Introduce only the storage operations actually needed, backed by an S3 client with configurable endpoint, region, bucket, credentials, and addressing mode where required. Separate object keys from provider delivery URLs.
3. Store originals and generated variants externally. Remove dependence on local persistent files and Nginx fallback. Temporary processing files, if needed, must be disposable.
4. Update backend URL generation; coordinate [frontend media integration](../../skippit-web/.plans/2026-09-08-portable-frontend-media.md) for image configuration and consumers. Keep private objects private and provide authorized delivery or expiring signed links as agreed.
5. Handle the real database/object-write failure boundary so failed uploads cannot appear successfully available. Align deletion with agreed retention semantics.
6. Supply a repeatable file transfer/backfill procedure with counts/checksums and a mapping from existing records to objects. Account for missing originals/variants and old URLs. Define a consistent snapshot/cutover procedure.

## Acceptance

- Exercise every supported upload category, orientation/conversion, all requested sizes, document permissions, and agreed delete behavior.
- Restart Spring with no upload volume; uploaded files remain available.
- Run against two approved S3-compatible endpoints by changing configuration only; verify any used signing/addressing behavior on both.
- Migrate a representative existing file set and verify records, counts/checksums, old-link handling, and UI screenshots for images.
- Exercise failed object writes and verify the agreed consistency behavior.

## Rollback

Retain source files and a database snapshot until acceptance. Define how writes during cutover are captured before switching back; retaining old files alone does not protect new uploads.
