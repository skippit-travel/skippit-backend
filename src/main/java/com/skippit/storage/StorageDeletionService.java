package com.skippit.storage;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StorageDeletionService {
    private final JdbcTemplate jdbc;
    private final S3ObjectStorage storage;

    public StorageDeletionService(JdbcTemplate jdbc, S3ObjectStorage storage) {
        this.jdbc = jdbc;
        this.storage = storage;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deletePending(String filename) {
        var rows = jdbc.queryForList("select content_type, upload_type from skp_storage_deletion where filename = ? for update", filename);
        for (var row : rows) {
            String uploadType = (String) row.get("upload_type");
            boolean storedPrivately = uploadType != null && UploadType.valueOf(uploadType).isStoredPrivately();
            for (String key : MediaKeys.keys(filename, SkippitFile.ContentType.valueOf((String) row.get("content_type")))) {
                if (storedPrivately) storage.deletePrivate(key);
                else storage.delete(key);
            }
        }
        jdbc.update("delete from skp_storage_deletion where filename = ?", filename);
    }
}
