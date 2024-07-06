package com.skippit.service.file;

import com.skippit.security.model.AuthUser;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.user.User;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadDatabaseUserService.SPRING_KEY)
public class UploadDatabaseUserService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.skippit.service.file.image.UploadDatabaseUserService";

	private final UserService userService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadDatabaseUserService(UserService userService, SkippitFileService skippitFileService) {
		this.userService = userService;
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Collections.singletonList(UploadType.USER);
	}

	@Override
	public SkippitFile writeToDatabase(
			Long owner,
			UploadType uploadType,
			MultipartFile file
	) {

		skippitFileService.deleteByUser(owner);
		User user = userService.findOne(owner);

		// Create database entry
		SkippitFile skippitFile = TransformFile.get(file, uploadType);
		skippitFile.setUserDetails(user.getUserDetails());

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
