package com.skippit.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestEquipmentCategoryList implements NAUSYS_RestList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestEquipmentCategory> equipmentCategories;
}
