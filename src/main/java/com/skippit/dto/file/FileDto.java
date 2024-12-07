package com.skippit.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.file.UploadType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FileDto extends BaseModelDto implements IFileDto {
    private String filename;
    private String alt;
    private UploadType uploadType;
}
