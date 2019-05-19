package com.tnt.skipper.transform;

import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.file.SkipperFile;

/**
 *
 * @author TnT
 *
 */
public class TransformFile {
    public static final FileDto toDto(SkipperFile ent) {
        FileDto dto = new FileDto();
        dto.setId(ent.getId());
        dto.setFilename(ent.getFilename());
        dto.setAlt(ent.getAlt());
        dto.setType(ent.getType());
        return dto;
    }
}
