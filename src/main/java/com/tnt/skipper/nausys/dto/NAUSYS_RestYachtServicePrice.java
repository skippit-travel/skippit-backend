package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class NAUSYS_RestYachtServicePrice {
    private Long id;
    private Long serviceId;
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
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate validPeriodFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate validPeriodTo;
    private String validMinPax;
    private String validMaxPax;
    private List<Long> validForBases;
    private String minimumPrice;
    private Integer minDuration;
    private Integer maxDuration;
    private Boolean onRequestOnly;
}
