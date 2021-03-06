package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.file.OwnerType;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * @author TnT
 */
@Service(UploadFacade.SPRING_KEY)
public class UploadFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadFacade";

	private final AccountService accountService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadFacade(
			AccountService accountService,
			SkippitFileService skippitFileService
	) {
		this.accountService = accountService;
		this.skippitFileService = skippitFileService;
	}

	/**
	 * Upload images/docs
	 *
	 * @param user Logged in user
	 * @param uploadType In what type of content does the upload refers to
	 * @param ownerType What is the type of the file owner
	 * @param files Array of files to be uploaded
	 * @return List of uploaded FileDtos
	 * @throws IOException May throw IO exception
	 */
	public List<FileDto> upload(AuthUser user, UploadType uploadType, String owner, OwnerType ownerType, MultipartFile[] files) throws IOException {

		// Get account for user
		Account account = OwnerType.CREW_PROFILE.equals(ownerType)
				? accountService.findByUser(user.getId())
				: null;

		// Array list to hold created photos ids
		List<FileDto> response = new ArrayList<>();
		for ( MultipartFile file : files ) {

			// If file empty or
			// Content type not allowed, continue
			if (
					file.isEmpty() ||
					!Arrays.asList(SkippitFile.ContentType.values())
							.contains(SkippitFile.ContentType.get(file.getContentType()))
			) continue;

			// Create database entry
			SkippitFile photo = new SkippitFile();
			photo.setFilename(UUID.randomUUID().toString());
			photo.setOriginalFilename(file.getOriginalFilename());
			photo.setContentType(file.getContentType());
			photo.setOriginalSize(file.getSize());
			photo.setUploadType(uploadType);
			photo.setOwnerType(ownerType);
			photo.setOwnerCrewProfile(account);
			photo = skippitFileService.save(photo);

			// Create files in file system
			UploadFactory
					.get(SkippitFile.ContentType.get(file.getContentType()))
					.writeToFileSystem(
							Arrays.asList(SkippitFile.SIZE.values()),
							photo.getFilename(),
							file
					);

			// Add photo id to the response object
			response.add(TransformFile.toDto((photo)));
		}

		return response;
	}

	/**
	 * Delete file by id
	 *
	 * @param id Id of file to delete
	 */
	// TODO: check if logged in user is the owner of the photo before deleting
	public void delete(AuthUser user, Long id) {
		skippitFileService.delete(id);
	}
}
