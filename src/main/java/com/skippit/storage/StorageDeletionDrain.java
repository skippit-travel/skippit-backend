package com.skippit.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StorageDeletionDrain {
    private static final Logger log = LoggerFactory.getLogger(StorageDeletionDrain.class);
    private final JdbcTemplate jdbc;
    private final StorageDeletionService deletions;

    public StorageDeletionDrain(JdbcTemplate jdbc, StorageDeletionService deletions) {
        this.jdbc = jdbc;
        this.deletions = deletions;
    }

    @Scheduled(initialDelayString = "${skippit.storage.deletion-drain.initial-delay}", fixedDelayString = "${skippit.storage.deletion-drain.delay}")
    public void drain() {
        var filenames = jdbc.queryForList("select filename from skp_storage_deletion order by filename", String.class);
        int failures = 0;
        for (String filename : filenames) {
            try {
                deletions.deletePending(filename);
            } catch (RuntimeException exception) {
                failures++;
                log.error("Storage deletion remains pending for {}", filename, exception);
            }
        }
        if (failures > 0) throw new IllegalStateException("Deletion queue has " + failures + " failed files; retry after resolving them");
    }
}
