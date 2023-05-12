package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtSeason {
    private Long seasonId;
    private Long baseId;
    private Long locationId;
    private List<NAUSYS_RestYachtAdditionalEquipmentPrice> additionalYachtEquipment;
    private List<NAUSYS_RestYachtServicePrice> services;
    private List<NAUSYS_RestYachtPrice> prices;
    private List<NAUSYS_RestDiscount> regularDiscounts;
}
