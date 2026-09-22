package com.skippit.service.file;

import com.skippit.security.model.AuthUser;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.storage.MediaProcessor;
import com.skippit.service.file.storage.S3ObjectStorage;
import com.skippit.service.file.storage.MediaKeys;
import com.skippit.transform.TransformFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service(UploadFacade.SPRING_KEY)
public class UploadFacade {
    public static final String SPRING_KEY = "com.skippit.service.file.UploadFacade";
    private static final Logger log = LoggerFactory.getLogger(UploadFacade.class);
    private final SkippitFileService skippitFileService;
    private final MediaProcessor processor;
    private final S3ObjectStorage storage;
    private final TransactionTemplate transaction;

    public UploadFacade(SkippitFileService skippitFileService, MediaProcessor processor,
                        S3ObjectStorage storage, TransactionTemplate transaction) {
        this.skippitFileService = skippitFileService;
        this.processor = processor;
        this.storage = storage;
        this.transaction = transaction;
    }

    // Store objects before opening the transaction that replaces the previous file.
    @Transactional(propagation = Propagation.NEVER)
    public SkippitFile upload(Long owner, UploadType uploadType, MultipartFile multipartFile, MediaMetadata meta)
            throws IOException {
        var file = TransformFile.get(multipartFile, uploadType);
        var objects = processor.prepare(file, multipartFile.getBytes(), meta);
        try {
            for (var object : objects.entrySet()) {
                storage.put(object.getKey(), object.getValue(), file.getContentType().getType());
            }
            return transaction.execute(status -> UploadDatabaseFactory.get(uploadType).writeToDatabase(owner, file));
        } catch (RuntimeException exception) {
            for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
                try {
                    storage.delete(key);
                } catch (RuntimeException cleanupFailure) {
                    log.error("Failed to remove abandoned upload object {}. Reconcile storage before cutover.", key, cleanupFailure);
                    exception.addSuppressed(cleanupFailure);
                }
            }
            throw exception;
        }
    }

    public void delete(AuthUser user, Long id) {
        skippitFileService.deleteForOwner(id, user.getId());
    }
}
