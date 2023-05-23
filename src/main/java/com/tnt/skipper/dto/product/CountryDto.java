package com.tnt.skipper.dto.product;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CountryDto extends BaseModelDto {
    private String code;
    private String code2;
    private String name;
}
