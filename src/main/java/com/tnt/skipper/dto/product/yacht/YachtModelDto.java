package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtModelDto extends BaseModelDto {
    private String name;
    private Float beam; // aka width
    private Float length; // aka loa(length overall)
    private Float draught; // aka draft
    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer displacement;
    private YachtCategoryDto category;
    private YachtBuilderDto builder;
}
