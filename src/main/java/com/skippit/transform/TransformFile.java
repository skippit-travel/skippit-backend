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
import com.skippit.service.file.storage.MediaKeys;
import com.skippit.service.file.storage.MediaUrls;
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
    public static IFileDto toDto(SkippitFile file, MediaUrls mediaUrls) {
        if (file == null) return null;
        if (SkippitFile.getImagesTypes().contains(file.getContentType())) {
            return TransformFile.toImage(file, mediaUrls);
        }
        else if (SkippitFile.getDocumentTypes().contains(file.getContentType())) {
            return TransformFile.toDocDto(file, mediaUrls);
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
    public static DocDto toDocDto(SkippitFile file, MediaUrls mediaUrls) {
        if (file == null) return null;
        return DocDto.builder()
                .id(file.getId())
                .filename(file.getFilename())
                .alt(file.getAlt())
                .uploadType(file.getUploadType())
                .url(mediaUrls.url(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL)))
                .build();
    }

    /**
     * Converts a SkippitFile object to an ImageDto object with the appropriate properties set.
     *
     * @param file SkippitFile
     * @return ImageDto
     */
    public static ImageDto toImage(SkippitFile file, MediaUrls mediaUrls) {
        if (file == null) return null;
        return ImageDto.builder()
                .id(file.getId())
                .alt(file.getAlt())
                .uploadType(file.getUploadType())
                .original(TransformFile.getImageUrl(file, SkippitFile.SIZE.ORIGINAL, mediaUrls))
                .thumbnail(TransformFile.getImageUrl(file, SkippitFile.SIZE.THUMBNAIL, mediaUrls))
                .small(TransformFile.getImageUrl(file, SkippitFile.SIZE.SMALL, mediaUrls))
                .medium(TransformFile.getImageUrl(file, SkippitFile.SIZE.MEDIUM, mediaUrls))
                .large(TransformFile.getImageUrl(file, SkippitFile.SIZE.LARGE, mediaUrls))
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

    private static String getImageUrl(SkippitFile file, SkippitFile.SIZE size, MediaUrls mediaUrls) {
        return mediaUrls.url(MediaKeys.key(file.getFilename(), file.getContentType(), size));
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
