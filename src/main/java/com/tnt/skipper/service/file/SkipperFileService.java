package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.repository.file.SkipperFileRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 *
 * @author TnT
 *
 */
@Service(SkipperFileService.SPRING_KEY)
public class SkipperFileService extends AbstractService<SkipperFile, SkipperFileRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.file.SkipperFileService";

	/**
	 * Constructor
	 *
	 * @param repo
	 */
	@Autowired
	public SkipperFileService(SkipperFileRepository repo) {
		super(repo);
	}

	/**
	 *
	 * @param basePath
	 * @param uuid
	 * @return
	 */
	public static String createDirectory(String basePath, String uuid) {
		String path = getPath(uuid);
		String dirPath = basePath + "/" + path;
		File directory = new File(dirPath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}
		return dirPath;
	}

	/**
	 *
	 * @param uuid
	 * @return
	 */
	public static String getPath(String uuid) {
		String[] pathChars = uuid.split("");
		return pathChars[0] + "/" + pathChars[1] + "/" + pathChars[2];
	}

	/**
	 *
	 * @param image
	 * @return
	 */
	public static BufferedImage dropAlpha(BufferedImage image) {
		if ( image.getColorModel().hasAlpha() ) {
			BufferedImage noAlpha = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
			noAlpha.getGraphics().drawImage(image, 0, 0, null);
			image = noAlpha;
		}
		return image;
	}

	/**
	 *
	 * @param image
	 * @return
	 * @throws IOException
	 */
	public static byte[] convertToBytes(BufferedImage image) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write( image, "jpg", baos );
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();
		return imageInByte;
	}
}
