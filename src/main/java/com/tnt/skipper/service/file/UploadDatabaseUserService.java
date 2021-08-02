package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformFile;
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
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.image.UploadDatabaseUserService";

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
			AuthUser authUser,
			UploadType uploadType,
			MultipartFile file
	) {

		skippitFileService.deleteByUser(authUser.getId());
		User user = userService.findOne(authUser.getId());

		// Create database entry
		SkippitFile skippitFile = TransformFile.get(file, uploadType);
		skippitFile.setUserDetails(user.getUserDetails());

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
