package com.tnt.skipper.service.file;

import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.utils.FileUtils;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @author TnT
 */
public abstract class UploadFilesystemImageService implements UploadFilesystemService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.ImageUploadService";

	@Value("${skippit.paths.upload.images}")
	protected String imagesBasePath;
	protected final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	protected UploadFilesystemImageService(SkippitFileService skippitFileService) {
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<SkippitFile.ContentType> getContentTypes() {
		return SkippitFile.getImagesTypes();
	}

	@Override
	public void writeToFileSystem(SkippitFile skippitFile, MultipartFile multipartFile, MediaMetadata meta) throws IOException {

		// Create root directory if it does not exist
		File directory = new File(imagesBasePath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		// The extension without the dot
		String formatName = skippitFile.getContentType().getExtension().substring(1);

		// Get buffered image from multipart file
		BufferedImage originalImage = ImageIO.read(multipartFile.getInputStream());

		// Decide how many degrees need to rotate, if any
		int deg = 0;
		if (meta != null && meta.getOrientation() != null) {
			if (meta.getOrientation() == 3 || meta.getOrientation() == 4) deg = 180;
			if (meta.getOrientation() == 5 || meta.getOrientation() == 6) deg = 90;
			if (meta.getOrientation() == 7 || meta.getOrientation() == 8) deg = -90;
		}

		originalImage = Thumbnails.of(originalImage)
				.size(originalImage.getWidth(), originalImage.getHeight())
				.rotate(deg)
				.outputFormat(formatName)
				.asBufferedImage();

		String path = FileUtils.createDirectory(imagesBasePath, skippitFile.getFilename());
		ImageIO.write(
				originalImage,
				formatName,
				new File(path + skippitFile.getFilename() + skippitFile.getContentType().getExtension())
		);
	}

	@Override
	public ByteArrayOutputStream createSize(SkippitFile.SIZE size, String filename) throws IOException {

		SkippitFile file = skippitFileService.findByFilename(filename);
		String path = FileUtils.createDirectory(imagesBasePath, filename);
		String formatName = file.getContentType().getExtension().substring(1); // The extension without the dot
		BufferedImage originalImage = ImageIO.read(new File(path + filename + file.getContentType().getExtension()));
		String sizeStr = "-" + size.getWidth();

		// Create resize version of image
		BufferedImage image = Thumbnails.of(originalImage)
					.size(size.getWidth(), size.getWidth())
					.asBufferedImage();

		// Write image to filesystem
		ImageIO.write(
				image,
				formatName,
				new File(path + filename + sizeStr + file.getContentType().getExtension())
		);

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ImageIO.write(image, formatName, outputStream);
		return outputStream;
	}
}
