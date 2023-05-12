package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtPrice {
    private Long id;
    private String dateFrom;
    private String dateTo;
    private Float price;
    private String currency;
    private String type;
    private List<Long> locationId;
}
