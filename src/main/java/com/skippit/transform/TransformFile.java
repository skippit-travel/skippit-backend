package com.skippit.transform;

import com.skippit.dto.file.DocDto;
import com.skippit.dto.file.FileDto;
import com.skippit.dto.file.IFileDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.product.yacht.YachtImage;
import com.skippit.nausys.model.NssYachtImage;
import com.skippit.nausys.dto.NAUSYS_RestYachtPicture;
import com.skippit.utils.Globals;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * @author TnT
 */
public class TransformFile {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformFile() {}

    public static SkippitFile get(Long id) {
        return SkippitFile
                .builder()
                .id(id)
                .build();
    }

    public static SkippitFile get(MultipartFile multipartFile, UploadType uploadType) {
        // Original content type
        SkippitFile.ContentType originalContentType = SkippitFile.ContentType.get(multipartFile.getContentType());

        // Final content type. For image types force JPEG
        SkippitFile.ContentType finalContentType = SkippitFile.getImagesTypes().contains(originalContentType)
                ? SkippitFile.ContentType.JPEG
                : originalContentType;

        SkippitFile skippitFile = new SkippitFile();
        skippitFile.setStatus(Status.ACTIVE);
        skippitFile.setFilename(UUID.randomUUID().toString());
        skippitFile.setOriginalFilename(multipartFile.getOriginalFilename());
        skippitFile.setOriginalSize(multipartFile.getSize());
        skippitFile.setContentType(finalContentType);
        skippitFile.setOriginalContentType(originalContentType);
        skippitFile.setUploadType(uploadType);

        return skippitFile;
    }

    /**
     * Converts a SkippitFile object into an appropriate IFileDto based on the content type.
     *
     * @param file SkippitFile
     * @return IFileDto
     */
    public static IFileDto toDto(SkippitFile file) {
        if (file == null) return null;
        if (SkippitFile.getImagesTypes().contains(file.getContentType())) {
            return TransformFile.toImage(file);
        }
        else if (SkippitFile.getDocumentTypes().contains(file.getContentType())) {
            return TransformFile.toDocDto(file);
        }
        return TransformFile.toFileDto(file);
    }

    /**
     * Transform SkippitFile to FileDto
     *
     * @param ent File to be transformed
     * @return The transformed DTO
     */
    public static FileDto toFileDto(SkippitFile ent) {
        if (ent == null) return null;
        var dto = new FileDto();
        dto.setId(ent.getId());
        dto.setFilename(ent.getFilename());
        dto.setAlt(ent.getAlt());
        dto.setUploadType(ent.getUploadType());
        return dto;
    }

    /**
     * Transforms a SkippitFile object into a DocDto object.
     *
     * @param file SkippitFile
     * @return DocDto
     */
    public static DocDto toDocDto(SkippitFile file) {
        if (file == null) return null;
        return DocDto.builder().build();
    }

    /**
     * Converts a SkippitFile object to an ImageDto object with the appropriate properties set.
     *
     * @param file SkippitFile
     * @return ImageDto
     */
    public static ImageDto toImage(SkippitFile file) {
        if (file == null) return null;
        return ImageDto.builder()
                .id(file.getId())
                .alt(file.getAlt())
                .uploadType(file.getUploadType())
                .original(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.ORIGINAL))
                .thumbnail(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.THUMBNAIL))
                .small(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.SMALL))
                .medium(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.MEDIUM))
                .large(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.LARGE))
                .build();
    }

    public static ImageDto toImageFromNausys(String url) {
        return ImageDto.builder()
                .alt("")
                .uploadType(UploadType.GALLERY)
                .original(url)
                .thumbnail(url)
                .small(url)
                .medium(url)
                .large(url)
                .build();
    }

    public static String getImageUrl(String filename, SkippitFile.SIZE size) {
        if (filename == null) return null;
        var pathToken = String.format("/images/%s/%s/%s", filename.charAt(0), filename.charAt(1), filename.charAt(2));
        var sizeToken = (size != null && size.getWidth() != null)
                ? String.format("--%s", size.getWidth())
                : "";
        var extensionToken = ".jpg";
        return String.format("%s://%s%s/%s%s%s", Globals.PROTOCOL, Globals.BASE_DOMAIN, pathToken, filename, sizeToken, extensionToken);
    }

    public static String getDocUrl(String filename) {
        return String.format("/docs/%s/%s.pdf", String.join("/", filename.split("", 3)), filename);
    }

    public static NssYachtImage toNssYachtImage(NAUSYS_RestYachtPicture image) {
        return NssYachtImage.builder()
                .src(image.getSrc())
                .catalogPhoto(image.getCatalogPhoto())
                .layoutPicture(image.getLayoutPicture())
                .mainPicture(image.getMainPicture())
                .build();
    }

    public static YachtImage toYachtImage(NAUSYS_RestYachtPicture image) {
        return com.skippit.model.product.yacht.YachtImage.builder()
                .src(image.getSrc())
                .catalogPhoto(image.getCatalogPhoto())
                .layoutPicture(image.getLayoutPicture())
                .mainPicture(image.getMainPicture())
                .build();
    }
}
