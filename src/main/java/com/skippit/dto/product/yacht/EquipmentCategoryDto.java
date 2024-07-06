package com.skippit.dto.product.yacht;

import com.skippit.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class EquipmentCategoryDto extends BaseModelDto {
    private String name;
    private List<EquipmentDto> equipment;
}
