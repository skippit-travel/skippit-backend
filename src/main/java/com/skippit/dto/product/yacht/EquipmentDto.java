package com.skippit.dto.product.yacht;

import com.skippit.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class EquipmentDto extends BaseModelDto {
    private String name;
    private EquipmentCategoryDto equipmentCategory;
}
