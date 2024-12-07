package com.skippit.dto.file;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.file.UploadType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ImageDto extends BaseModelDto implements IFileDto {
    private String alt;
    private String original;
    private String thumbnail;
    private String small;
    private String medium;
    private String large;
    private UploadType uploadType;
}
