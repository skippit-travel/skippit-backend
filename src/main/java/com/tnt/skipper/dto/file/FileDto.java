package com.tnt.skipper.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.file.PhotoType;
import lombok.Data;

/**
 *
 * @author TnT
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FileDto extends BaseModelDto {
    private String filename;
    private String alt;
    private PhotoType type;
}
