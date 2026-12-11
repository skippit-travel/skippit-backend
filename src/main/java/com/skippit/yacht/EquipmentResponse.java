package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record EquipmentResponse(@NotNull Long id, String name, EquipmentCategoryResponse equipmentCategory) {
    public static EquipmentResponse from(Equipment equipment, Locale locale) {
        if (equipment == null) return null;
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getName().get(locale),
                EquipmentCategoryResponse.from(equipment.getEquipmentCategory(), locale)
        );
    }
}
