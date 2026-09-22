package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;

import java.util.List;

/**
 * @author TnT
 */
interface UploadDatabaseService {
	List<UploadType> getUploadTypes();
	SkippitFile writeToDatabase(Long owner, SkippitFile skippitFile);
}
