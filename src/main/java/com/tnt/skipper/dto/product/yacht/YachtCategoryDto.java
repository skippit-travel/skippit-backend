package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtCategoryDto extends BaseModelDto {
    private String name;
}
