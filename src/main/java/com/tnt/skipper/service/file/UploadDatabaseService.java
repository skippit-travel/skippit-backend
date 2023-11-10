package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author TnT
 */
interface UploadDatabaseService {
	List<UploadType> getUploadTypes();
	SkippitFile writeToDatabase(Long userId, UploadType uploadType, MultipartFile file);
}
