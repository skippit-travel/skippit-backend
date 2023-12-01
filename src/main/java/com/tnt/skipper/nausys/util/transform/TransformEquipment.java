package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.EquipmentCategoryDto;
import com.tnt.skipper.dto.product.yacht.EquipmentDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.yacht.Equipment;
import com.tnt.skipper.model.product.yacht.EquipmentCategory;
import com.tnt.skipper.model.product.yacht.YachtEquipmentAssoc;
import com.tnt.skipper.nausys.dto.NAUSYS_RestEquipment;
import com.tnt.skipper.nausys.dto.NAUSYS_RestEquipmentCategory;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtEquipment;

public class TransformEquipment {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformEquipment() {}

    public static Equipment get(Long id) {
        return Equipment.builder()
                .nausysId(id)
                .build();
    }

    public static EquipmentCategory getCategory(Long id) {
        return EquipmentCategory.builder()
                .nausysId(id)
                .build();
    }

    public static Equipment fromNausys(NAUSYS_RestEquipment dto) {
        return Equipment.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .equipmentCategory(TransformEquipment.getCategory(dto.getCategoryId()))
                .build();
    }

    public static EquipmentCategory fromNausys(NAUSYS_RestEquipmentCategory dto) {
        return EquipmentCategory.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static YachtEquipmentAssoc fromNausys(Long yachtId, NAUSYS_RestYachtEquipment dto) {
        return YachtEquipmentAssoc.builder()
                .nausysId(dto.getId())
                .quantity(dto.getQuantity())
                .yacht(TransformYacht.get(yachtId))
                .equipment(TransformEquipment.get(dto.getEquipmentId()))
                .build();
    }

    public static EquipmentDto toDto(Equipment equipment) {
        if (equipment == null) return null;
        return EquipmentDto.builder()
                .id(equipment.getId())
                .name(equipment.getName().getTextEN())
                .equipmentCategory(TransformEquipment.toDto(equipment.getEquipmentCategory(), false))
                .build();
    }

    public static EquipmentCategoryDto toDto(EquipmentCategory category, boolean transformEquipment) {
        if (category == null) return null;
        return EquipmentCategoryDto.builder()
                .id(category.getId())
                .name(category.getName().getTextEN())
                .equipment(
                    transformEquipment
                        ? category.getEquipment().stream()
                            .map(TransformEquipment::toDto)
                            .toList()
                        : null
                )
                .build();
    }
}
