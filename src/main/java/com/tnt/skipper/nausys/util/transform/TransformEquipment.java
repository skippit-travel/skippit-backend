package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.Equipment;
import com.tnt.skipper.model.product.EquipmentCategory;
import com.tnt.skipper.model.product.YachtEquipmentAssoc;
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
                .name(dto.getName().getTextEN())
                .equipmentCategory(TransformEquipment.getCategory(dto.getCategoryId()))
                .build();
    }

    public static EquipmentCategory fromNausys(NAUSYS_RestEquipmentCategory dto) {
        return EquipmentCategory.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName().getTextEN())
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
}
