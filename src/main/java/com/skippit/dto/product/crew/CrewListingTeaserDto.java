package com.skippit.dto.product.crew;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.file.FileDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CrewListingTeaserDto extends BaseModelDto {
    private String name;
    private FileDto userPhoto;
}
