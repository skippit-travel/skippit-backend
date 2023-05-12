package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtServicePrice {
    private Long id;
    @Deprecated
    private String price;
    private String currency;
    private Long priceMeasureId;
    private String calculationType;
    private NAUSYS_RestInternationalText description;
    private Boolean obligatory;
    private String amount;
    private Boolean amountIsPercentage;
    private String percentageCalculationType;
    private String validPeriodFrom;
    private String validPeriodTo;
    private String validMinPax;
    private String validMaxPax;
    private List<Long> validForBases;
    private String minimumPrice;
    private Integer minDuration;
    private Integer maxDuration;
    private Boolean onRequestOnly;
}
