package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestYachtEquipment {
    private Long id;
    private Integer quantity;
    private Long equipmentId;
    private Boolean highlight;
    private NAUSYS_RestInternationalText comment;
}
