package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.utils.FileUtils;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.filters.Canvas;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;

/**
 * @author TnT
 */
@Service(ImageUploadService.SPRING_KEY)
public class ImageUploadService implements UploadService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.ImageUploadService";

	@Value("${skippit.paths.upload.images}")
	private String imagesBasePath;

	@Override
	public List<SkippitFile.ContentType> getContentTypes() {
		return SkippitFile.getImagesTypes();
	}

	@Override
	public void writeToFileSystem(List<SkippitFile.SIZE> sizes, String filename, MultipartFile multipartFile) throws IOException {

		// Create root directory if it does not exist
		File directory = new File(imagesBasePath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}

		String path = FileUtils.createDirectory(imagesBasePath, filename);
		String imagePath = path + "/" + filename;

		BufferedImage originalImage = ImageIO.read(multipartFile.getInputStream());
		originalImage = Thumbnails.of(originalImage)
				.size(originalImage.getWidth(), originalImage.getHeight())
				.addFilter(new Canvas(originalImage.getWidth(), originalImage.getHeight(), Positions.CENTER, Color.WHITE))
				.asBufferedImage();

		originalImage = dropAlpha(originalImage);

		for ( SkippitFile.SIZE size : sizes ) {

			BufferedImage image = size.getWidth() != null
					? Thumbnails.of(originalImage)
						.size(size.getWidth(), size.getWidth())
						.asBufferedImage()
					: originalImage;

			String sizeStr = Optional.ofNullable(size.getWidth())
					.map(width -> "-" + width.toString())
					.orElse("");

			ImageIO.write(
					image,
					"jpg",
					new File(imagePath + sizeStr + ".jpg")
			);
		}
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
