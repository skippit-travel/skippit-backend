package com.skippit.service.file;

import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadDatabaseSkipperIDService.SPRING_KEY)
public class UploadDatabaseSkipperIDService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.skippit.service.file.UploadDatabaseSkipperIDService";

	private final CrewService crewService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param skippitFileService SkippitFileService
	 */
	public UploadDatabaseSkipperIDService(CrewService crewService, SkippitFileService skippitFileService) {
		this.crewService = crewService;
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Collections.singletonList(UploadType.IDENTITY_CARD);
	}

	@Override
	public SkippitFile writeToDatabase(
			Long owner,
			UploadType uploadType,
			MultipartFile file
	) {
		var skipper = crewService.findOne(owner);

		// Create database entry
		SkippitFile skippitFile = TransformFile.get(file, uploadType);
        skippitFile.setStatus(Status.HIDDEN);
		skippitFile.setProduct(skipper);

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
