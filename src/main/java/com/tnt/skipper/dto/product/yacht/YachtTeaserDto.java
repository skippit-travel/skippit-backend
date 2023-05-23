package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.product.CharterBaseDto;
import com.tnt.skipper.dto.product.LocationDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class YachtTeaserDto extends BaseModelDto {
    private String name;
    private CharterBaseDto base;
    private LocationDto location;
}
