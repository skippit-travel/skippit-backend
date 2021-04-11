package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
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
	 * @param authUser Logged in user
	 * @param uploadType In what type of content does the upload refers to
	 * @param file Multipart file to be uploaded
	 * @return List of uploaded FileDtos
	 * @throws IOException May throw IO exception
	 */
	public SkippitFile upload(AuthUser authUser, UploadType uploadType, SkippitFile.ContentType contentType, MultipartFile file)
			throws IOException
	{
		// Save the file in Database
		SkippitFile photo = UploadDatabaseFactory
				.get(uploadType)
				.writeToDatabase(authUser, uploadType, contentType, file);

		// Create files in file system
		UploadFilesystemFactory
				.get(SkippitFile.ContentType.get(file.getContentType()))
				.writeToFileSystem(photo.getFilename(), file);

		return photo;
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
