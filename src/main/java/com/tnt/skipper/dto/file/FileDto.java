package com.tnt.skipper.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.file.UploadType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FileDto extends BaseModelDto {
    private String filename;
    private String alt;
    private UploadType uploadType;
}
