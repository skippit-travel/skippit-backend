package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkipperFile;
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
import java.util.EnumMap;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@Service
public class ImageServiceImpl implements ImageService {

    @Value("${skippit.paths.upload.images}")
    private String imagesBasePath;

    @Override
    public Map<SkipperFile.SIZE, BufferedImage> generateSizes(MultipartFile file) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        image = Thumbnails.of(image)
                .size(image.getWidth(), image.getHeight())
                .addFilter(new Canvas(image.getWidth(), image.getHeight(), Positions.CENTER, Color.WHITE))
                .asBufferedImage();

        image = dropAlpha(image);

        int sizeThumb = SkipperFile.SIZE.THUMBNAIL.getWidth();
        int sizeSmall = SkipperFile.SIZE.SMALL.getWidth();
        int sizeMedium = SkipperFile.SIZE.MEDIUM.getWidth();
        int sizeLarge = SkipperFile.SIZE.LARGE.getWidth();

        BufferedImage thumbnail = Thumbnails.of(image)
                .size(sizeThumb, sizeThumb)
                .asBufferedImage();

        BufferedImage small = Thumbnails.of(image)
                .size(sizeSmall, sizeSmall)
                .asBufferedImage();

        BufferedImage medium = Thumbnails.of(image)
                .size(sizeMedium, sizeMedium)
                .asBufferedImage();

        BufferedImage large = Thumbnails.of(image)
                .size(sizeLarge, sizeLarge)
                .asBufferedImage();

        Map<SkipperFile.SIZE, BufferedImage> generatedImageMap = new EnumMap<>(SkipperFile.SIZE.class);
        generatedImageMap.put(SkipperFile.SIZE.THUMBNAIL, thumbnail);
        generatedImageMap.put(SkipperFile.SIZE.SMALL, small);
        generatedImageMap.put(SkipperFile.SIZE.MEDIUM, medium);
        generatedImageMap.put(SkipperFile.SIZE.LARGE, large);
        generatedImageMap.put(SkipperFile.SIZE.ORIGINAL, image);
        return generatedImageMap;
    }

    @Override
    public void writeToFileSystem(String filename, Map<SkipperFile.SIZE, BufferedImage> imageMap) throws IOException{

        // Create root directory if it does not exist
        File directory = new File(imagesBasePath);
        if ( !directory.exists() ) {
            directory.mkdirs();
        }

        String path = FileUtils.createDirectory(imagesBasePath, filename);
        String imagePath = path + "/" + filename;
        for (Map.Entry<SkipperFile.SIZE, BufferedImage> entry : imageMap.entrySet()) {
            String size = "";
            if ( entry.getKey().getWidth() != null ) {
                size = "-" + entry.getKey().getWidth().toString();
            }

            ImageIO.write(
                    entry.getValue(),
                    "jpg",
                    new File(imagePath + size + ".jpg")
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
