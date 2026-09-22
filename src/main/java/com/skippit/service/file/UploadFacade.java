package com.skippit.service.file;

import com.skippit.security.model.AuthUser;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.skippit.service.file.storage.MediaProcessor;
import com.skippit.service.file.storage.ObjectStorage;
import com.skippit.service.file.storage.MediaKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author TnT
 */
@Service(UploadFacade.SPRING_KEY)
public class UploadFacade {
	public static final String SPRING_KEY = "com.skippit.service.file.UploadFacade";

	private static final Logger log = LoggerFactory.getLogger(UploadFacade.class);
    private final SkippitFileService skippitFileService;
    private final MediaProcessor processor;
    private final ObjectStorage storage;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadFacade(SkippitFileService skippitFileService, MediaProcessor processor, ObjectStorage storage) {
        this.processor = processor;
        this.storage = storage;
		this.skippitFileService = skippitFileService;
	}

	/**
	 * Upload images/docs
	 *
	 * @param owner The owner of the uploaded media
	 * @param uploadType In what type of content does the upload refers to
	 * @param multipartFile Multipart file to be uploaded
	 * @return List of uploaded FileDtos
	 * @throws IOException May throw IO exception
	 */
	@Transactional(rollbackFor = IOException.class)
	public SkippitFile upload(Long owner, UploadType uploadType, MultipartFile multipartFile, MediaMetadata meta)
			throws IOException
	{
		// Save the file in Database
		SkippitFile skippitFile = UploadDatabaseFactory
				.get(uploadType)
				.writeToDatabase(owner, uploadType, multipartFile);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) return;
                for (String key : MediaKeys.keys(skippitFile.getFilename(), skippitFile.getContentType())) {
                    try {
                        storage.delete(key);
                    } catch (RuntimeException exception) {
                        log.error("Failed to remove abandoned upload object {}. Reconcile storage before cutover.", key, exception);
                    }
                }
            }
        });
        var objects = processor.prepare(skippitFile, multipartFile.getBytes(), meta);
        for (var object : objects.entrySet()) {
            storage.put(object.getKey(), object.getValue(), skippitFile.getContentType().getType());
        }

		return skippitFile;
	}

    /**
     * Delete file by id
     *
     * @param id The id of the file to be deleted
     */
    public void delete(Long id) {
        skippitFileService.delete(id);
    }

	/**
	 * Delete file by id
	 *
	 * @param user Logged in user
	 * @param id Id of file to delete
	 */
	public void delete(AuthUser user, Long id) {
		skippitFileService.deleteForOwner(id, user.getId());
	}
}
