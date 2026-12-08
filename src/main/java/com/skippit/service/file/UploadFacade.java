package com.skippit.service.file;

import com.skippit.model.base.Status;
import com.skippit.security.model.AuthUser;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.storage.MediaProcessor;
import com.skippit.service.file.storage.S3ObjectStorage;
import com.skippit.service.file.storage.MediaKeys;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;

@Service
public class UploadFacade {
    private static final Logger log = LoggerFactory.getLogger(UploadFacade.class);
    private final SkippitFileService skippitFileService;
    private final CrewService crewService;
    private final UserService userService;
    private final MediaProcessor processor;
    private final S3ObjectStorage storage;
    private final TransactionTemplate transaction;

    public UploadFacade(SkippitFileService skippitFileService, CrewService crewService, UserService userService,
                        MediaProcessor processor, S3ObjectStorage storage, TransactionTemplate transaction) {
        this.skippitFileService = skippitFileService;
        this.crewService = crewService;
        this.userService = userService;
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
            return transaction.execute(status -> writeToDatabase(owner, uploadType, file));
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

    private SkippitFile writeToDatabase(Long owner, UploadType uploadType, SkippitFile file) {
        switch (uploadType) {
            case USER -> {
                skippitFileService.deleteByUser(owner);
                var user = userService.findById(owner)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
                file.setUserDetails(user.getUserDetails());
            }
            case CV, QUALIFICATION, GALLERY -> file.setProduct(crewService.findById(owner).orElse(null));
            case IDENTITY_CARD -> {
                file.setStatus(Status.HIDDEN);
                file.setProduct(crewService.findById(owner).orElse(null));
            }
            case COMPANY_LOGO -> {
            }
        }
        return skippitFileService.save(file);
    }

    public void delete(AuthUser user, Long id) {
        skippitFileService.deleteForOwner(id, user.getId());
    }
}
