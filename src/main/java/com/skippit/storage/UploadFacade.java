package com.skippit.storage;

import com.skippit.common.Status;
import com.skippit.product.ProductRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.skipper.SkipperService;
import com.skippit.user.UserService;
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
import java.util.List;

@Service
public class UploadFacade {
    private static final Logger log = LoggerFactory.getLogger(UploadFacade.class);
    private final SkippitFileService skippitFileService;
    private final SkipperService skipperService;
    private final UserService userService;
    private final MediaProcessor processor;
    private final S3ObjectStorage storage;
    private final TransactionTemplate transaction;
    private final StorageDeletionService deletions;
    private final ProductRepository productRepository;

    public UploadFacade(SkippitFileService skippitFileService, SkipperService skipperService, UserService userService,
                        MediaProcessor processor, S3ObjectStorage storage, TransactionTemplate transaction,
                        StorageDeletionService deletions, ProductRepository productRepository) {
        this.skippitFileService = skippitFileService;
        this.skipperService = skipperService;
        this.userService = userService;
        this.processor = processor;
        this.storage = storage;
        this.transaction = transaction;
        this.deletions = deletions;
        this.productRepository = productRepository;
    }

    // Store objects before opening the transaction that replaces the previous file.
    @Transactional(propagation = Propagation.NEVER)
    public SkippitFile upload(Long owner, UploadType uploadType, MultipartFile multipartFile, MediaMetadata meta)
            throws IOException {
        var file = TransformFile.get(multipartFile, uploadType);
        var objects = processor.prepare(file, multipartFile.getBytes(), meta);
        boolean storedPrivately = uploadType.isStoredPrivately();
        Written written;
        try {
            for (var object : objects.entrySet()) {
                if (storedPrivately) storage.putPrivate(object.getKey(), object.getValue(), file.getContentType().getType());
                else storage.put(object.getKey(), object.getValue(), file.getContentType().getType());
            }
            written = transaction.execute(status -> writeToDatabase(owner, uploadType, file));
        } catch (RuntimeException exception) {
            for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
                try {
                    if (storedPrivately) storage.deletePrivate(key);
                    else storage.delete(key);
                } catch (RuntimeException cleanupFailure) {
                    log.error("Failed to remove abandoned upload object {}.", key, cleanupFailure);
                    exception.addSuppressed(cleanupFailure);
                }
            }
            throw exception;
        }
        for (String filename : written.replacedFilenames()) {
            try {
                deletions.deletePending(filename);
            } catch (RuntimeException exception) {
                log.error("Storage deletion remains pending for {}; the deletion drain retries it.", filename, exception);
            }
        }
        return written.file();
    }

    private Written writeToDatabase(Long owner, UploadType uploadType, SkippitFile file) {
        List<String> replacedFilenames = List.of();
        switch (uploadType) {
            case USER -> {
                var user = userService.findLockedById(owner)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
                replacedFilenames = skippitFileService.deleteUserPhotos(user.getUserDetails().getId());
                file.setUserDetails(user.getUserDetails());
            }
            case CV, QUALIFICATION -> file.setProduct(skipperService.findById(owner).orElse(null));
            case GALLERY -> file.setProduct(productRepository.findById(owner).orElse(null));
            case IDENTITY_CARD -> {
                file.setStatus(Status.HIDDEN);
                file.setProduct(skipperService.findById(owner).orElse(null));
            }
            case OWNERSHIP_PROOF -> file.setStatus(Status.HIDDEN);
            case COMPANY_LOGO -> {
            }
        }
        return new Written(skippitFileService.save(file), replacedFilenames);
    }

    public void delete(AuthUser authUser, Long id) {
        userService.findById(authUser.getId()).ifPresent(user -> skippitFileService.deleteForOwner(id, user));
    }

    private record Written(SkippitFile file, List<String> replacedFilenames) {
    }
}
