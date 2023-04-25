package com.tnt.skipper.dto.product.yacht;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder(toBuilder = true)
public class EquipmentCategoryDto implements Serializable {
    private Long id;
    private String code;
    private String label;
    private List<EquipmentDto> items;
}
