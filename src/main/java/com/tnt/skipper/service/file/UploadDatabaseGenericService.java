package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadDatabaseGenericService.SPRING_KEY)
public class UploadDatabaseGenericService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadDatabaseGenericService";

	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	public UploadDatabaseGenericService(SkippitFileService skippitFileService) {
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Collections.singletonList(UploadType.COMPANY_LOGO);
	}

	@Override
	public SkippitFile writeToDatabase(
			Long userId,
			UploadType uploadType,
			MultipartFile file
	) {
		// Create database entry
		SkippitFile skippitFile = TransformFile.get(file, uploadType);

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
