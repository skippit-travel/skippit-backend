package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record EquipmentCategoryResponse(Long id, String name) {
    public static EquipmentCategoryResponse from(EquipmentCategory category) {
        if (category == null) return null;
        return new EquipmentCategoryResponse(category.getId(), category.getName().get(Locale.ENGLISH));
    }
}
