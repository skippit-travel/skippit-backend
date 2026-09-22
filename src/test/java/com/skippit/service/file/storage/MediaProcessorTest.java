package com.skippit.service.file.storage;

import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.transform.TransformFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockMultipartFile;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import static org.assertj.core.api.Assertions.*;

class MediaProcessorTest {
    private final MediaProcessor processor = new MediaProcessor();

    static byte[] image(String format) throws Exception {
        var image = new BufferedImage(600, 300, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setColor(Color.BLUE);
        graphics.fillRect(0, 0, 300, 300);
        graphics.dispose();
        if (format.equals("jpg")) {
            var rgb = new BufferedImage(600, 300, BufferedImage.TYPE_INT_RGB);
            var g = rgb.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();
            image = rgb;
        }
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        return output.toByteArray();
    }

    @ParameterizedTest
    @EnumSource(UploadType.class)
    void createsEveryVariantForEveryUploadCategory(UploadType type) throws Exception {
        var input = new MockMultipartFile("file", "photo.png", "image/png", image("png"));
        var file = TransformFile.get(input, type);
        var result = processor.prepare(file, input.getBytes(), null);
        assertThat(result).hasSize(5);
        for (var size : SkippitFile.SIZE.values()) {
            var decoded = ImageIO.read(new ByteArrayInputStream(result.get(MediaKeys.key(file.getFilename(), file.getContentType(), size))));
            assertThat(decoded).isNotNull();
            if (size.getWidth() != null) {
                assertThat(decoded.getWidth()).isLessThanOrEqualTo(size.getWidth());
                assertThat(decoded.getWidth()).isEqualTo(2 * decoded.getHeight());
            }
            assertThat(new Color(decoded.getRGB(decoded.getWidth() - 1, 0)).getRed()).isGreaterThan(240);
        }
    }

    @Test
    void rotatesJpegAndDoesNotRotateStoredOriginalAgain() throws Exception {
        var input = new MockMultipartFile("file", "photo.jpg", "image/jpeg", image("jpg"));
        var file = TransformFile.get(input, UploadType.USER);
        var meta = new MediaMetadata();
        meta.setOrientation(6);
        var result = processor.prepare(file, input.getBytes(), meta);
        byte[] original = result.get(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL));
        var decoded = ImageIO.read(new ByteArrayInputStream(original));
        assertThat(decoded.getWidth()).isEqualTo(300);
        assertThat(decoded.getHeight()).isEqualTo(600);
        assertThat(processor.backfill(file, original).get(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL)))
                .isEqualTo(original);
    }

    @ParameterizedTest
    @EnumSource(value = SkippitFile.ContentType.class, names = {"PDF", "DOC", "DOCX"})
    void documentsKeepTheirBytesAndActualExtension(SkippitFile.ContentType type) throws Exception {
        var properties = new StorageProperties();
        properties.setPublicUrl("https://media.example.test/bucket/");
        var mediaUrls = new MediaUrls(properties);
        byte[] input = new byte[]{1, 2, 3};
        var file = TransformFile.get(new MockMultipartFile("file", "cv" + type.getExtension(), type.getType(), input), UploadType.CV);
        var result = processor.prepare(file, input, null);
        String key = MediaKeys.key(file.getFilename(), type, SkippitFile.SIZE.ORIGINAL);
        assertThat(result).containsOnlyKeys(key);
        assertThat(result.get(key)).isEqualTo(input);
        assertThat(TransformFile.toDocDto(file, mediaUrls).getUrl()).isEqualTo("https://media.example.test/bucket/" + key);
        assertThat(TransformFile.toDocDto(file, mediaUrls).getFilename()).isEqualTo(file.getFilename());
    }

    @Test
    void mediaUrlInstancesCannotOverwriteEachOther() {
        var properties = new StorageProperties();
        properties.setPublicUrl("https://first.example/media/");
        var first = new MediaUrls(properties);
        properties.setPublicUrl("https://second.example/bucket");
        var second = new MediaUrls(properties);
        assertThat(first.url("images/photo.jpg")).isEqualTo("https://first.example/media/images/photo.jpg");
        assertThat(second.url("images/photo.jpg")).isEqualTo("https://second.example/bucket/images/photo.jpg");
    }

    @Test
    void corruptImageFailsBeforeObjectsAreWritten() {
        var input = new MockMultipartFile("file", "broken.jpg", "image/jpeg", new byte[]{1});
        assertThatIOException().isThrownBy(() -> processor.prepare(TransformFile.get(input, UploadType.USER), new byte[]{1}, null));
    }
}
