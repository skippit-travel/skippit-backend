package com.skippit.service.file.storage;

import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class MediaProcessor {
    public Map<String, byte[]> prepare(SkippitFile file, byte[] input, MediaMetadata metadata) throws IOException {
        if (!SkippitFile.getImagesTypes().contains(file.getContentType())) {
            return Map.of(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL), input);
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(input));
        if (image == null) throw new IOException("Unsupported or corrupt image");
        if (file.getOriginalContentType() == SkippitFile.ContentType.PNG) {
            var opaque = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
            var graphics = opaque.createGraphics();
            try {
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
                graphics.drawImage(image, 0, 0, null);
            } finally {
                graphics.dispose();
            }
            image = opaque;
        } else if (metadata != null && metadata.getOrientation() != null) {
            int degrees = switch (metadata.getOrientation()) {
                case 3, 4 -> 180;
                case 5, 6 -> 90;
                case 7, 8 -> -90;
                default -> 0;
            };
            image = Thumbnails.of(image).scale(1).rotate(degrees).asBufferedImage();
        }
        return variants(file, image, null);
    }

    // Existing originals are already rotated/converted; preserve their bytes during migration.
    public Map<String, byte[]> backfill(SkippitFile file, byte[] original) throws IOException {
        if (!SkippitFile.getImagesTypes().contains(file.getContentType())) {
            return prepare(file, original, null);
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(original));
        if (image == null) throw new IOException("Unsupported or corrupt image: " + file.getFilename());
        return variants(file, image, original);
    }

    private Map<String, byte[]> variants(SkippitFile file, BufferedImage original, byte[] originalBytes) throws IOException {
        Map<String, byte[]> result = new LinkedHashMap<>();
        String format = file.getContentType().getExtension().substring(1);
        for (var size : SkippitFile.SIZE.values()) {
            String key = MediaKeys.key(file.getFilename(), file.getContentType(), size);
            if (size == SkippitFile.SIZE.ORIGINAL && originalBytes != null) {
                result.put(key, originalBytes);
                continue;
            }
            BufferedImage image = size.getWidth() == null ? original
                    : Thumbnails.of(original).size(size.getWidth(), size.getWidth()).asBufferedImage();
            var output = new ByteArrayOutputStream();
            if (!ImageIO.write(image, format, output)) throw new IOException("Cannot encode " + format);
            result.put(key, output.toByteArray());
        }
        return result;
    }
}
