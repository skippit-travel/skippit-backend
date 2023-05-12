package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtAdditionalEquipmentPrice {
    private Long id;
    private Integer quantity;
    @Deprecated
    private String price;
    private String currency;
    private Long equipmentId;
    private NAUSYS_RestInternationalText comment;
    private Long priceMeasureId;
    private String calculationType;
    private NAUSYS_RestInternationalText condition;
    private String amount;
    private Boolean amountIsPercentage;
    private String percentageCalculationType;
    private List<Long> validForBases;
    private String minimumPrice;
    private Integer minDuration;
    private Integer maxDuration;
}
