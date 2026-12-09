# S3-compatible media

Configure `SKIPPIT_STORAGE_ENDPOINT`, `REGION`, `BUCKET`, `ACCESSKEY`, `SECRETKEY`,
`PATHSTYLE`, and `PUBLICURL` as shown in `.env.example`. These are independent of
`SKIPPIT_WEB_DOMAIN`. An empty endpoint uses AWS S3; omitted explicit credentials
use the AWS SDK default credential chain. The bucket must already exist. Grant
the backend PutObject, GetObject, and DeleteObject, and allow anonymous GetObject
on the public delivery endpoint. Bucket policies/CDN setup remain operator work.
The application does not provision buckets or change access policies. Local
Compose provisions its MinIO bucket through the separate `minio-init` service.

Uploads store the processed original plus 160, 320, 960, and 1440 pixel bounding-box
variants before opening a short database transaction to save the row and replace
any previous user photo. Image processing and S3 writes do not occupy a database
transaction or connection. JPEG orientation and PNG-to-JPEG
conversion (white background) preserve the existing processing rules. PNG metadata
rotation remains unchanged from the old implementation. Documents retain their
PDF, DOC, or DOCX bytes and extension. Image DTOs keep their existing URL fields;
document DTOs now include `id`, `filename`, `uploadType`, and an absolute `url`.
Which responses include each file is unchanged. Nausys URLs are unchanged.

Keys retain the three-character directory layout, for example
`images/a/b/c/abc-uuid--320.jpg` and `docs/a/b/c/abc-uuid.docx`.
No upload volume or Nginx missing-size fallback is used. The frontend must allow
the public storage hostname in `next.config.js` before its next build.

Deleting a file queues its filename in `skp_storage_deletion` in the same database
transaction (Flyway V3). ORM deletion, including cascade/orphan deletion, attempts
object cleanup after commit. Storage failures are logged and remain queued; a
successful HTTP deletion means the row was removed, while public objects can
remain accessible until retry succeeds. Direct SQL deletion also queues work.
Inspect the queue with `SELECT * FROM skp_storage_deletion ORDER BY queued_at;`.

A new profile photo replaces the old one with one SQL delete, while it holds a lock
on the user's row, so parallel uploads by one user leave exactly one photo. That
delete queues the old files through the trigger, and the upload removes their
objects itself once its transaction has ended, before it answers. A failed removal
is logged and stays queued for the drain.

`StorageDeletionDrain` drains the queue in the application: one minute after
startup, then 10 minutes after each run ends, so two drains never overlap in one
process. It locks and commits one filename at a time. Failed files remain queued
for the next run while other files continue; each failure is logged. Deletes are
idempotent; concurrent drainers, such as two backends during a deploy, lock queue
rows.

A failed S3 write or database save attempts cleanup of every possible new key.
A failed replacement leaves the previous photo and objects intact. Image processing
finishes before any writes. A process killed before cleanup, or an unavailable object store, can leave
unreferenced objects. Compare bucket keys with the current file keys and
pending deletions before removing those objects; do not blindly delete a bucket.
Database and S3 operations are not a distributed transaction.

## Focused verification

Unit checks need no services:

```sh
timeout 240 ./mvnw -q clean -Dtest=MediaProcessorTest test
```

`StorageIntegrationTest` starts a Spring server on a random port against throwaway PostgreSQL and
MinIO containers (Testcontainers, so Docker must run). It runs with every `./mvnw test`, or alone:

```sh
timeout 240 ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test
```

Results are in `target/surefire-reports`. The test saves synthetic media and DTOs in
`.plans/scratch/` for local visual checks.
