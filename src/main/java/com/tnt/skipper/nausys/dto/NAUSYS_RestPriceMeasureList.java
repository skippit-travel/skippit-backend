package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestPriceMeasureList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestPriceMeasure> priceMeasures;
}
