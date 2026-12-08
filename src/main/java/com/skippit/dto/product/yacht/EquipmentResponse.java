package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.yacht.Equipment;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record EquipmentResponse(Long id, String name, EquipmentCategoryResponse equipmentCategory) {
    public static EquipmentResponse from(Equipment equipment) {
        if (equipment == null) return null;
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName().get(Locale.ENGLISH),
                EquipmentCategoryResponse.from(equipment.getEquipmentCategory())
        );
    }
}
