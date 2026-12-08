package com.skippit.service.file.storage;

import com.skippit.model.file.SkippitFile;
import jakarta.persistence.PostRemove;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class StorageDeletionListener {
    private static final Logger log = LoggerFactory.getLogger(StorageDeletionListener.class);
    private final StorageDeletionService deletions;

    public StorageDeletionListener(StorageDeletionService deletions) {
        this.deletions = deletions;
    }

    @PostRemove
    public void removed(SkippitFile file) {
        String filename = file.getFilename();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    deletions.deletePending(filename);
                } catch (RuntimeException exception) {
                    log.error("Storage deletion remains pending for {}; the deletion drain retries it.", filename, exception);
                }
            }
        });
    }
}
