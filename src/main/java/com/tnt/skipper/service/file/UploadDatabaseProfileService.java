package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.service.account.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * @author TnT
 */
@Service(UploadDatabaseProfileService.SPRING_KEY)
public class UploadDatabaseProfileService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.image.UploadDatabaseProfileService";

	private final AccountService accountService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 * @param skippitFileService SkippitFileService
	 */
	public UploadDatabaseProfileService(AccountService accountService, SkippitFileService skippitFileService) {
		this.accountService = accountService;
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Arrays.asList(
				UploadType.CV,
				UploadType.LICENCE,
				UploadType.PROFILE
		);
	}

	@Override
	public SkippitFile writeToDatabase(
			AuthUser authUser,
			UploadType uploadType,
			SkippitFile.ContentType contentType,
			MultipartFile file
	) {
		Account account = accountService.findByUser(authUser.getId());

		// Create database entry
		SkippitFile photo = new SkippitFile();
		photo.setFilename(UUID.randomUUID().toString());
		photo.setOriginalFilename(file.getOriginalFilename());
		photo.setOriginalSize(file.getSize());
		photo.setContentType(contentType);
		photo.setUploadType(uploadType);
		photo.setProfile(account);

		// Save and return new file
		return skippitFileService.save(photo);
	}
}
