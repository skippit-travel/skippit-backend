package com.tnt.skipper.service.file;

import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.model.file.SkippitFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * @author TnT
 */
public interface UploadFilesystemService {
	List<SkippitFile.ContentType> getContentTypes();
	void writeToFileSystem(SkippitFile skippitFile, MultipartFile multipartFile, MediaMetadata meta) throws IOException;
	ByteArrayOutputStream createSize(SkippitFile.SIZE size, String filename) throws IOException;
}
