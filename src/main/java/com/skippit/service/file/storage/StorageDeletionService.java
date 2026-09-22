package com.skippit.service.file.storage;

import com.skippit.model.file.SkippitFile;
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
        var types = jdbc.queryForList("select content_type from skp_storage_deletion where filename = ? for update",
                String.class, filename);
        for (String type : types) {
            for (String key : MediaKeys.keys(filename, SkippitFile.ContentType.valueOf(type))) storage.delete(key);
        }
        jdbc.update("delete from skp_storage_deletion where filename = ?", filename);
    }

}
