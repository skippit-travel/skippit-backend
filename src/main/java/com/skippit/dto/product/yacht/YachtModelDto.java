package com.skippit.dto.product.yacht;

import com.skippit.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtModelDto extends BaseModelDto {
    private String name;
    private Float beam;
    private Float length;
    private Float draught;
    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer displacement;
    private YachtCategoryDto category;
    private YachtBuilderDto builder;
}
