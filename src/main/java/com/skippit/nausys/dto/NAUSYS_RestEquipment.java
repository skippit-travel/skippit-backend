package com.skippit.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestEquipment {
    private Long id;
    private Long categoryId;
    private NAUSYS_RestInternationalText name;
}
