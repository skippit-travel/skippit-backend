package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public interface UploadService {
	List<SkippitFile.ContentType> getContentTypes();
	void writeToFileSystem(List<SkippitFile.SIZE> sizes, String filename, MultipartFile multipartFile) throws IOException;
}
