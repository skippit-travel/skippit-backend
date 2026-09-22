package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.product.crew.CrewService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadDatabaseSkipperService.SPRING_KEY)
public class UploadDatabaseSkipperService implements UploadDatabaseService {
	public static final String SPRING_KEY = "com.skippit.service.file.UploadDatabaseSkipperService";

	private final CrewService crewService;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param skippitFileService SkippitFileService
	 */
	public UploadDatabaseSkipperService(CrewService crewService, SkippitFileService skippitFileService) {
		this.crewService = crewService;
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<UploadType> getUploadTypes() {
		return Arrays.asList(
				UploadType.CV,
				UploadType.QUALIFICATION,
				UploadType.GALLERY
		);
	}

	@Override
	public SkippitFile writeToDatabase(
			Long owner,
			SkippitFile skippitFile
	) {
        var skipper = crewService.findOne(owner);

		skippitFile.setProduct(skipper);

		// Save and return new file
		return skippitFileService.save(skippitFile);
	}
}
