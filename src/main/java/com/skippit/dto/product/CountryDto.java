package com.skippit.dto.product;

import com.skippit.dto.base.BaseModelDto;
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
