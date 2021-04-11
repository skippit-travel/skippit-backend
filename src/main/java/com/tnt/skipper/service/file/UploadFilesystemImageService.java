package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.utils.FileUtils;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.filters.Canvas;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @author TnT
 */
@Service(UploadFilesystemImageService.SPRING_KEY)
public class UploadFilesystemImageService implements UploadFilesystemService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.ImageUploadService";

	@Value("${skippit.paths.upload.images}")
	private String imagesBasePath;
	private final SkippitFileService skippitFileService;

	/**
	 * Constructor
	 *
	 * @param skippitFileService SkippitFileService
	 */
	@Autowired
	public UploadFilesystemImageService(SkippitFileService skippitFileService) {
		this.skippitFileService = skippitFileService;
	}

	@Override
	public List<SkippitFile.ContentType> getContentTypes() {
		return SkippitFile.getImagesTypes();
	}

	@Override
	public void writeToFileSystem(String filename, MultipartFile multipartFile) throws IOException {

		// Create root directory if it does not exist
		File directory = new File(imagesBasePath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		// Get buffered image from multipart file
		BufferedImage originalImage = ImageIO.read(multipartFile.getInputStream());
		originalImage = Thumbnails.of(originalImage)
				.size(originalImage.getWidth(), originalImage.getHeight())
				.addFilter(new Canvas(originalImage.getWidth(), originalImage.getHeight(), Positions.CENTER, Color.WHITE))
				.asBufferedImage();

		originalImage = dropAlpha(originalImage);

		String path = FileUtils.createDirectory(imagesBasePath, filename);
		ImageIO.write(
				originalImage,
				"jpg",
				new File(path + filename + ".jpg")
		);
	}

	@Override
	public ByteArrayOutputStream createSize(SkippitFile.SIZE size, String filename) throws IOException {

		SkippitFile file = skippitFileService.findByFilename(filename);
		String path = FileUtils.createDirectory(imagesBasePath, filename);
		BufferedImage originalImage = ImageIO.read(new File(path + filename + file.getContentType().getExtension()));
		String sizeStr = "-" + size.getWidth();

		// Create resize version of image
		BufferedImage image = Thumbnails.of(originalImage)
					.size(size.getWidth(), size.getWidth())
					.asBufferedImage();

		// Write image to filesystem
		ImageIO.write(
				image,
				"jpg",
				new File(path + filename + sizeStr + file.getContentType().getExtension())
		);

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ImageIO.write(image, "jpg", outputStream);
		return outputStream;
	}

	/**
	 *
	 * @param image The buffered imaged for which to drop alpha
	 * @return The newly created buffered image without alpha and with TYPE_INT_RGB index color model
	 */
	private BufferedImage dropAlpha(BufferedImage image) {

		BufferedImage noAlpha = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

		// Make any transparent parts white
		if (noAlpha.getTransparency() == Transparency.TRANSLUCENT) {
			// NOTE: For BITMASK images, the color model is likely IndexColorModel,
			// and this model will contain the "real" color of the transparent parts
			// which is likely a better fit than unconditionally setting it to white.

			// Fill background  with white
			Graphics2D graphics = noAlpha.createGraphics();
			try {
				graphics.setComposite(AlphaComposite.DstOver); // Set composite rules to paint "behind"
				graphics.setPaint(Color.WHITE);
				graphics.fillRect(0, 0, noAlpha.getWidth(), noAlpha.getHeight());
			}
			finally {
				graphics.dispose();
			}
		}

		noAlpha.getGraphics().drawImage(image, 0, 0, null);
		return noAlpha;
	}
}
