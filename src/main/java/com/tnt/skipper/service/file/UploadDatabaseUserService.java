package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.transform.TransformUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @author TnT
 */
@Service(UploadDatabaseUserService.SPRING_KEY)
public class UploadDatabaseUserService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.image.UploadDatabaseUserService";

	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadDatabaseUserService(SkippitFileService skippitFileService) {
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Collections.singletonList(UploadType.PROFILE);
	}

	@Override
	public SkippitFile writeToDatabase(
			AuthUser authUser,
			UploadType uploadType,
			SkippitFile.ContentType contentType,
			MultipartFile file
	) {

		skippitFileService.deleteByUser(authUser.getId());

		// Create database entry
		SkippitFile photo = new SkippitFile();
		photo.setFilename(UUID.randomUUID().toString());
		photo.setOriginalFilename(file.getOriginalFilename());
		photo.setOriginalSize(file.getSize());
		photo.setContentType(contentType);
		photo.setUploadType(uploadType);
		photo.setUser(TransformUser.get(authUser.getId()));

		// Save and return new file
		return skippitFileService.save(photo);
	}
}
