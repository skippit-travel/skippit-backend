package com.tnt.skipper.dto.product.yacht;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class EquipmentDto {
    private Long id;
    private String code;
    private String label;
}
