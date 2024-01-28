package com.tnt.skipper.service.file;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.TransformFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadDatabaseCrewIDService.SPRING_KEY)
public class UploadDatabaseCrewIDService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadDatabaseCrewIDService";

	private final CrewService crewService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param skippitFileService SkippitFileService
	 */
	public UploadDatabaseCrewIDService(CrewService crewService, SkippitFileService skippitFileService) {
		this.crewService = crewService;
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Collections.singletonList(UploadType.IDENTITY_CARD);
	}

	@Override
	public SkippitFile writeToDatabase(
			Long userId,
			UploadType uploadType,
			MultipartFile file
	) {
		Crew crew = crewService.findByUser(userId);

		// Create database entry
		SkippitFile skippitFile = TransformFile.get(file, uploadType);
        skippitFile.setStatus(Status.HIDDEN);
		skippitFile.setCrew(crew);

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
