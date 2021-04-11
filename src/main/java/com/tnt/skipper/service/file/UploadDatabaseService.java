package com.tnt.skipper.service.file;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author TnT
 */
public interface UploadDatabaseService {
	List<UploadType> getUploadTypes();
	SkippitFile writeToDatabase(AuthUser authUser, UploadType uploadType, SkippitFile.ContentType contentType, MultipartFile file);
}
