package com.tnt.skipper.service.file;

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
	public void writeToFileSystem(String filename, MultipartFile multipartFile) throws IOException {

		// Create root directory if it does not exist
		File directory = new File(docsBasePath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		// Write document to file system
		String path = FileUtils.createDirectory(docsBasePath, filename);
		String docPath = path + "/" + filename;
		String extension = getExtension(multipartFile.getContentType());
		Files.write(Paths.get(docPath + extension), multipartFile.getBytes());
	}

	@Override
	public ByteArrayOutputStream createSize(SkippitFile.SIZE size, String filename) {
		return null;
	}

	/**
	 * Get file extension by content type
	 *
	 * @param contentType The content type string
	 * @return The calculated extension
	 */
	private String getExtension(String contentType) {
		return SkippitFile.ContentType
				.get(contentType)
				.getExtension();
	}
}
