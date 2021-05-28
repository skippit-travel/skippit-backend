package com.tnt.skipper.transform;

import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.file.SkippitFile;

/**
 * @author TnT
 */
public class TransformFile {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformFile() {}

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
