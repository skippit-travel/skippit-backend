package com.tnt.skipper.dto.product;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class LocationDto extends BaseModelDto {
    private String name;
    private Float latitude;
    private Float longitude;
    private RegionDto region;
}
