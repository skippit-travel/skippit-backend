package com.tnt.skipper.transform;

import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.file.ImageDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.product.yacht.YachtImage;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtPicture;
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
     * Transform SkippitFile to FileDto
     *
     * @param ent File to be transformed
     * @return The transformed DTO
     */
    public static FileDto toDto(SkippitFile ent) {
        if (ent == null) return null;
        var dto = new FileDto();
        dto.setId(ent.getId());
        dto.setFilename(ent.getFilename());
        dto.setAlt(ent.getAlt());
        dto.setUploadType(ent.getUploadType());
        return dto;
    }

    public static ImageDto toImage(SkippitFile file) {
        return ImageDto.builder()
                .id(file.getId())
                .alt(file.getAlt())
                .src(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.ORIGINAL))
                .small(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.SMALL))
                .medium(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.MEDIUM))
                .large(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.LARGE))
                .thumbnail(TransformFile.getImageUrl(file.getFilename(), SkippitFile.SIZE.THUMBNAIL))
                .build();
    }

    public static ImageDto toImageFromNausys(String url) {
        return ImageDto.builder()
                .alt("")
                .src(url)
                .small(url)
                .medium(url)
                .large(url)
                .thumbnail(url)
                .build();
    }

    public static String getImageUrl(String filename, SkippitFile.SIZE size) {
        if (filename == null) return null;
        var pathToken = String.format("/images/%s", String.join("/", filename.split("", 3)));
        var sizeToken = (size != null && size.getWidth() != null)
                ? String.format("-%s", size.getWidth())
                : "";
        var extensionToken = ".jpg";
        return String.format("%s/%s%s%s", filename, pathToken, sizeToken, extensionToken);
    }

    public static String getDocUrl(String filename) {
        return String.format("/docs/%s/%s.pdf", String.join("/", filename.split("", 3)), filename);
    }

    public static YachtImage fromNausys(NAUSYS_RestYachtPicture image) {
        return YachtImage.builder()
                .src(image.getSrc())
                .catalogPhoto(image.getCatalogPhoto())
                .layoutPicture(image.getLayoutPicture())
                .mainPicture(image.getMainPicture())
                .build();
    }
}
