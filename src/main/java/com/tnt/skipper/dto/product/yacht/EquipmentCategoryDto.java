package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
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
