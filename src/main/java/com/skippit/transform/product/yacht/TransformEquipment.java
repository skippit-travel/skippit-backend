package com.skippit.transform.product.yacht;

import com.skippit.dto.product.yacht.EquipmentCategoryDto;
import com.skippit.dto.product.yacht.EquipmentDto;
import com.skippit.model.product.yacht.Equipment;
import com.skippit.model.product.yacht.EquipmentCategory;

import java.util.Locale;

public class TransformEquipment {
    private TransformEquipment() {}

    public static EquipmentDto toDto(Equipment equipment) {
        if (equipment == null) return null;
        return EquipmentDto.builder()
                .id(equipment.getId())
                .name(equipment.getName().get(Locale.ENGLISH))
                .equipmentCategory(TransformEquipment.toDto(equipment.getEquipmentCategory(), false))
                .build();
    }

    public static EquipmentCategoryDto toDto(EquipmentCategory category, boolean transformEquipment) {
        if (category == null) return null;
        return EquipmentCategoryDto.builder()
                .id(category.getId())
                .name(category.getName().get(Locale.ENGLISH))
                .build();
    }
}
