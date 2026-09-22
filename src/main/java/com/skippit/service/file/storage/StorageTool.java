package com.skippit.service.file.storage;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.DriverManager;
import java.util.Arrays;
import java.util.HexFormat;

/** Offline migration and deletion recovery; uses only explicit environment settings, never application profiles. */
public final class StorageTool {
    private StorageTool() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || !(args[0].equals("drain-deletions") && args.length == 1
                || (args[0].equals("backfill") || args[0].equals("verify")) && args.length == 3)) {
            throw new IllegalArgumentException("Usage: backfill|verify <snapshot upload root> <new manifest.tsv> OR drain-deletions");
        }
        var properties = new StorageProperties();
        properties.setEndpoint(System.getenv("SKIPPIT_STORAGE_ENDPOINT"));
        properties.setRegion(System.getenv().getOrDefault("SKIPPIT_STORAGE_REGION", "us-east-1"));
        properties.setBucket(required("SKIPPIT_STORAGE_BUCKET"));
        properties.setAccessKey(System.getenv("SKIPPIT_STORAGE_ACCESSKEY"));
        properties.setSecretKey(System.getenv("SKIPPIT_STORAGE_SECRETKEY"));
        properties.setPathStyle(Boolean.parseBoolean(System.getenv().getOrDefault("SKIPPIT_STORAGE_PATHSTYLE", "true")));
        properties.setPublicUrl(required("SKIPPIT_STORAGE_PUBLICURL"));
        var mediaUrls = new MediaUrls(properties);
        try (var client = new StorageConfiguration().s3Client(properties);
             var connection = DriverManager.getConnection(required("SPRING_DATASOURCE_URL"),
                     required("SPRING_DATASOURCE_USERNAME"), required("SPRING_DATASOURCE_PASSWORD"))) {
            var storage = new S3ObjectStorage(client, properties);
            if (args[0].equals("drain-deletions")) {
                drainDeletions(connection, storage);
                return;
            }
            Path root = Path.of(args[1]).toRealPath();
            int records = 0;
            int objects = 0;
            int failures = 0;
            var processor = new MediaProcessor();
            try (var manifest = new PrintWriter(Files.newBufferedWriter(Path.of(args[2]), java.nio.file.StandardOpenOption.CREATE_NEW));
                 var statement = connection.createStatement();
                 var rows = statement.executeQuery("select id, filename, content_type, upload_type from skp_file order by id")) {
                manifest.println("id\tupload_type\tsource\tkey\tbytes\tsha256\tpublic_url");
                while (rows.next()) {
                    var file = SkippitFile.builder().id(rows.getLong(1)).filename(rows.getString(2))
                            .contentType(SkippitFile.ContentType.valueOf(rows.getString(3)))
                            .uploadType(UploadType.valueOf(rows.getString(4))).build();
                    try {
                        String originalKey = MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL);
                        Path originalPath = root.resolve(originalKey).toRealPath();
                        if (!originalPath.startsWith(root)) throw new IllegalArgumentException("Source outside snapshot root");
                        var prepared = processor.backfill(file, Files.readAllBytes(originalPath));
                        for (var object : prepared.entrySet()) {
                            Path existing = root.resolve(object.getKey());
                            if (!Files.isRegularFile(existing)) existing = root.resolve(object.getKey().replace("--", "-"));
                            byte[] bytes = object.getValue();
                            String source = "generated:" + originalKey;
                            if (Files.isRegularFile(existing)) {
                                Path real = existing.toRealPath();
                                if (!real.startsWith(root)) throw new IllegalArgumentException("Source outside snapshot root");
                                bytes = Files.readAllBytes(real);
                                source = root.relativize(real).toString();
                            }
                            if (args[0].equals("backfill")) storage.put(object.getKey(), bytes, file.getContentType().getType());
                            if (!Arrays.equals(bytes, storage.get(object.getKey()))) {
                                throw new IllegalStateException("Checksum mismatch: " + object.getKey());
                            }
                            String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                            manifest.printf("%d\t%s\t%s\t%s\t%d\t%s\t%s%n", file.getId(), file.getUploadType(), source,
                                    object.getKey(), bytes.length, sha, mediaUrls.url(object.getKey()));
                            objects++;
                        }
                        records++;
                    } catch (Exception exception) {
                        failures++;
                        System.err.println("File " + file.getId() + " (" + file.getFilename() + "): " + exception.getMessage());
                    }
                }
                if (manifest.checkError()) throw new IllegalStateException("Could not write migration manifest");
            }
            System.out.printf("Verified records=%d objects=%d failedRecords=%d%n", records, objects, failures);
            if (failures > 0) throw new IllegalStateException("Migration incomplete; resolve every failed record before cutover");
        }
    }

    static void drainDeletions(java.sql.Connection connection, S3ObjectStorage storage) throws java.sql.SQLException {
        var filenames = new java.util.ArrayList<String>();
        try (var statement = connection.createStatement();
             var rows = statement.executeQuery("select filename from skp_storage_deletion order by filename")) {
            while (rows.next()) filenames.add(rows.getString(1));
        }
        int failures = 0;
        connection.setAutoCommit(false);
        for (String filename : filenames) {
            try {
                try (var select = connection.prepareStatement("select content_type from skp_storage_deletion where filename = ? for update")) {
                    select.setString(1, filename);
                    try (var row = select.executeQuery()) {
                        if (row.next()) {
                            for (String key : MediaKeys.keys(filename, SkippitFile.ContentType.valueOf(row.getString(1)))) {
                                storage.delete(key);
                            }
                        }
                    }
                }
                try (var delete = connection.prepareStatement("delete from skp_storage_deletion where filename = ?")) {
                    delete.setString(1, filename);
                    delete.executeUpdate();
                }
                connection.commit();
            } catch (RuntimeException | java.sql.SQLException exception) {
                connection.rollback();
                failures++;
                System.err.println("Deletion remains pending for " + filename + ": " + exception.getMessage());
            }
        }
        if (failures > 0) throw new IllegalStateException("Deletion queue has " + failures + " failed files; retry after resolving them");
        System.out.println("Deletion queue drained.");
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
        return value;
    }
}
