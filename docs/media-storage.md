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
remain accessible until retry succeeds. Inspect with
`SELECT * FROM skp_storage_deletion ORDER BY queued_at;` and retry with the command
below. Direct SQL deletion also queues work but requires that command to drain it.
The drain command locks and commits one filename at a time. Failed files remain
queued while other files continue; any failure gives the command a nonzero exit.
No periodic scheduler is enabled by this phase. Run the drain command after a
restart or outage. Deletes are idempotent; concurrent drainers lock queue rows.

## Snapshot transfer and cutover

Use an approved isolated copy first. The commands below read only explicit
environment variables; they do not load Spring profiles or start the web server.
They require Java 21 and the repository's Maven wrapper. Export the destination
`SPRING_DATASOURCE_URL` (a JDBC URL), `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD`, and the storage variables from `.env.example` in
your shell. Do not commit a filled-in environment file.

1. Stop upload, replacement, and deletion traffic for the entire snapshot/transfer
   window. Take a consistent PostgreSQL snapshot and copy the upload directory
   with its `images/` and `docs/` subdirectories. Keep both immutable. Restore the
   database copy to the destination and apply Flyway migrations through backend
   startup before running the tool. Do not enable user traffic yet.
2. From the backend repository, run:
   ```sh
   timeout 1800 scripts/storage-tool.sh backfill /absolute/snapshot/uploads /absolute/new-manifest.tsv
   timeout 1800 scripts/storage-tool.sh verify /absolute/snapshot/uploads /absolute/verification.tsv
   timeout 300 scripts/storage-tool.sh drain-deletions
   ```
   Each manifest path must be new. Backfill writes deterministic keys and can be
   rerun with another manifest name. It retains original bytes and existing
   variants (accepting old single-dash disk names), generates missing variants,
   reads every object back, and compares bytes. Manifests map file id and upload
   category to source, key, byte count, SHA-256 checksum, and public URL. The tool
   prints record/object counts and fails if any record is missing or mismatched.
   Resolve missing originals from backup; never accept a partial migration.
3. Compare the successful record count to `SELECT count(*) FROM skp_file;`.
   There must be five objects per image and one per document. Verify anonymous
   HTTP access to the manifest URLs and open each upload category in the frontend.
   The tool verifies the authenticated storage API; it cannot establish that a
   CDN or bucket is publicly accessible. Freeze traffic until both checks pass.
4. Rebuild the frontend with all selected storage hosts in `images.remotePatterns`.
   Deploy the matching backend and frontend configuration. Remove the old Nginx
   missing-file fallback. For bookmarked old `/images/...` and `/docs/...` URLs,
   retain an explicit redirect from the old origin to the matching manifest URL
   during transition. Old documents use their actual extension; never force
   `.pdf`. Redirect configuration belongs to the hosting cutover, not application
   runtime. Test bookmarked URLs before retiring the old host.
5. Reopen traffic only after upload, download, variants, deletion, and restart
   checks succeed. Preserve snapshots and manifests until cutover acceptance.

A failed S3 write or database save attempts cleanup of every possible new key.
A failed replacement leaves the previous photo and objects intact. Image processing
finishes before any writes. A process killed before cleanup, or an unavailable object store, can leave
unreferenced objects. Compare bucket keys with the manifest/current file keys and
pending deletions before removing those objects; do not blindly delete a bucket.
Database and S3 operations are not a distributed transaction.

For rollback, stop writes first. Before reverting images/configuration, export all
new stored objects and the current database together; map `--<width>` keys back to
legacy `-<width>` filenames where necessary. Reconcile deletions as well. Restoring
only the pre-cutover upload directory loses new uploads. Restore the matching old
frontend/backend, database, and file snapshot only when losing post-snapshot writes
has been explicitly accepted. Do not drop the deletion queue during an outage.

## Focused verification

Unit checks need no services:

```sh
timeout 240 ./mvnw -q clean -Dtest=MediaProcessorTest test
```

The opt-in integration checks start a Spring server on a random port and expect
**disposable local services**. They insert fixtures and change the test bucket's
public-read policy. From the repository, with Docker available and ports
55433, 19000, and 19001 free, create those services:

```sh
docker run -d --rm --name skippit-phase3-db -e POSTGRES_PASSWORD=phase3-test -e POSTGRES_USER=skippit -e POSTGRES_DB=skippit -p 127.0.0.1:55433:5432 postgres:18-alpine
docker run -d --rm --name skippit-phase3-s3-a -e MINIO_ROOT_USER=phase3test -e MINIO_ROOT_PASSWORD=phase3-test-secret -p 127.0.0.1:19000:9000 minio/minio@sha256:14cea493d9a34af32f524e538b8346cf79f3321eff8e708c1e2960462bd8936e server /data
docker run -d --rm --name skippit-phase3-s3-b -e MINIO_ROOT_USER=phase3test -e MINIO_ROOT_PASSWORD=phase3-test-secret -p 127.0.0.1:19001:9000 minio/minio@sha256:14cea493d9a34af32f524e538b8346cf79f3321eff8e708c1e2960462bd8936e server /data
docker exec skippit-phase3-db pg_isready -U skippit
```

Wait until `pg_isready` reports accepting connections, then run:

```sh
timeout 240 env SKIPPIT_STORAGE_TESTS=true ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test
docker exec skippit-phase3-db createdb -U skippit skippit_b
timeout 240 env SKIPPIT_STORAGE_TESTS=true TEST_STORAGE_ENDPOINT=http://127.0.0.1:19001 TEST_DATABASE_URL=jdbc:postgresql://127.0.0.1:55433/skippit_b ./mvnw -q clean -Dtest=MediaProcessorTest,StorageIntegrationTest test
```

To verify previously stored media in a new Spring process before stopping the
services, run:

```sh
timeout 240 env SKIPPIT_STORAGE_TESTS=true TEST_STORAGE_RESTART=true ./mvnw -q clean -Dtest=StorageIntegrationTest#persistedMediaSurvivesBackendRestart test
```

Results are in `target/surefire-reports`. The tests save synthetic media/DTOs in
`.plans/scratch/` for local visual checks. After inspecting results, stop only
these disposable services:

```sh
docker stop skippit-phase3-db skippit-phase3-s3-a skippit-phase3-s3-b
```
