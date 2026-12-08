package com.skippit.nausys;

import com.skippit.nausys.dto.NAUSYS_RestYachtEquipment;
import com.skippit.yacht.Equipment;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtEquipmentAssoc;

public class TransformMigrateEquipment {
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
