package com.tnt.skipper.transform;

import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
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
        var dto = new FileDto();
        dto.setId(ent.getId());
        dto.setFilename(ent.getFilename());
        dto.setAlt(ent.getAlt());
        dto.setUploadType(ent.getUploadType());
        return dto;
    }
}
