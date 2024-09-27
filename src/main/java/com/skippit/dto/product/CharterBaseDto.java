package com.skippit.dto.product;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.location.LocationDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CharterBaseDto extends BaseModelDto {
    private Float latitude;
    private Float longitude;
    private LocationDto location;
}
