package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadFilesystemJPGService.SPRING_KEY)
public class UploadFilesystemJPGService extends UploadFilesystemImageService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.UploadFilesystemJPGService";

	@Override
	public List<SkippitFile.ContentType> getContentTypes() {
		return Arrays.asList(
			SkippitFile.ContentType.JPEG,
			SkippitFile.ContentType.PJPEG
		);
	}

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadFilesystemJPGService(SkippitFileService skippitFileService) {
		super(skippitFileService);
	}
}
