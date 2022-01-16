package com.tnt.skipper.service.file;

import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.utils.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadFilesystemDocService.SPRING_KEY)
public class UploadFilesystemDocService implements UploadFilesystemService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.DocUploadService";

	@Value("${skippit.paths.upload.docs}")
	private String docsBasePath;

	@Override
	public List<SkippitFile.ContentType> getContentTypes() {
		return SkippitFile.getDocumentTypes();
	}

	@Override
	public void writeToFileSystem(SkippitFile file, MultipartFile multipartFile, MediaMetadata meta) throws IOException {

		// Create root directory if it does not exist
		File directory = new File(docsBasePath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		// Write document to file system
		String path = FileUtils.createDirectory(docsBasePath, file.getFilename());
		String docPath = path + file.getFilename();
		Files.write(Paths.get(docPath + file.getContentType().getExtension()), multipartFile.getBytes());
	}

	@Override
	public ByteArrayOutputStream createSize(SkippitFile.SIZE size, String filename) {
		return null;
	}
}
