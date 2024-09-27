package com.skippit.transform.product.yacht;

import com.skippit.dto.product.yacht.EquipmentCategoryDto;
import com.skippit.dto.product.yacht.EquipmentDto;
import com.skippit.model.product.yacht.Equipment;
import com.skippit.model.product.yacht.EquipmentCategory;

import java.util.Locale;

public class TransformEquipment {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformEquipment() {}

    public static Equipment get(Long id) {
        return Equipment.builder()
                .id(id)
                .build();
    }

    public static EquipmentDto toDto(Equipment equipment) {
        if (equipment == null) return null;
        return EquipmentDto.builder()
                .id(equipment.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(equipment.getName().get(Locale.ENGLISH))
                .equipmentCategory(TransformEquipment.toDto(equipment.getEquipmentCategory(), false))
                .build();
    }

    public static EquipmentCategoryDto toDto(EquipmentCategory category, boolean transformEquipment) {
        if (category == null) return null;
        return EquipmentCategoryDto.builder()
                .id(category.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(category.getName().get(Locale.ENGLISH))
//                .equipment(
//                    transformEquipment
//                        ? category.getEquipment().stream()
//                            .map(TransformEquipment::toDto)
//                            .toList()
//                        : null
//                )
                .build();
    }
}
