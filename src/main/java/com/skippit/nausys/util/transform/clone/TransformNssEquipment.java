package com.skippit.nausys.util.transform.clone;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestEquipment;
import com.skippit.nausys.dto.NAUSYS_RestEquipmentCategory;
import com.skippit.nausys.dto.NAUSYS_RestYachtEquipment;
import com.skippit.nausys.model.NssEquipment;
import com.skippit.nausys.model.NssEquipmentCategory;
import com.skippit.nausys.model.NssYachtEquipmentAssoc;
import com.skippit.nausys.util.transform.TransformTranslation;

public class TransformNssEquipment {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformNssEquipment() {}

    public static NssEquipment get(Long id) {
        return NssEquipment.builder()
                .nausysId(id)
                .build();
    }

    public static NssEquipmentCategory getCategory(Long id) {
        return NssEquipmentCategory.builder()
                .nausysId(id)
                .build();
    }

    public static NssEquipment fromNausys(NAUSYS_RestEquipment dto) {
        return NssEquipment.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .equipmentCategory(TransformNssEquipment.getCategory(dto.getCategoryId()))
                .build();
    }

    public static NssEquipmentCategory fromNausys(NAUSYS_RestEquipmentCategory dto) {
        return NssEquipmentCategory.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static NssYachtEquipmentAssoc fromNausys(Long yachtId, NAUSYS_RestYachtEquipment dto) {
        return NssYachtEquipmentAssoc.builder()
                .nausysId(dto.getId())
                .quantity(dto.getQuantity())
                .nssYacht(TransformNssYacht.get(yachtId))
                .equipment(TransformNssEquipment.get(dto.getEquipmentId()))
                .build();
    }
}
