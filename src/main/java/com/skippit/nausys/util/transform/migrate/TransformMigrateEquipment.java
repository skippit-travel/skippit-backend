package com.skippit.nausys.util.transform.migrate;

import com.skippit.model.product.yacht.Equipment;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.product.yacht.YachtEquipmentAssoc;
import com.skippit.nausys.dto.NAUSYS_RestYachtEquipment;

public class TransformMigrateEquipment {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformMigrateEquipment() {}

    public static YachtEquipmentAssoc fromNausys(NAUSYS_RestYachtEquipment dto, Yacht yacht, Equipment equipment) {
        if (yacht == null || equipment == null) return null;
        return YachtEquipmentAssoc.builder()
                .id(new YachtEquipmentAssoc.ID(yacht.getId(), equipment.getId()))
                .quantity(dto.getQuantity())
                .yacht(yacht)
                .equipment(equipment)
                .build();
    }
}
