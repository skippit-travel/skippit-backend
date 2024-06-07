package com.tnt.skipper.dto.product.crew;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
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
