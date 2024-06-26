package com.tnt.skipper.service.file;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author TnT
 */
@Service(UploadFacade.SPRING_KEY)
public class UploadFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadFacade";

	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadFacade(SkippitFileService skippitFileService) {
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
	public SkippitFile upload(Long owner, UploadType uploadType, MultipartFile multipartFile, MediaMetadata meta)
			throws IOException
	{
		// Save the file in Database
		SkippitFile skippitFile = UploadDatabaseFactory
				.get(uploadType)
				.writeToDatabase(owner, uploadType, multipartFile);

		// Create files in file system
		UploadFilesystemFactory
				.get(SkippitFile.ContentType.get(multipartFile.getContentType()))
				.writeToFileSystem(skippitFile, multipartFile, meta);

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
