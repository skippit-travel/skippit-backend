package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.time.LocalTime;

@Data
public class NAUSYS_RestCharterBase {
    private Long id;
    private Long locationId;
    private Long companyId;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Float lat;
    private Float lon;
    private Long baseManagerId;
    private Long domainId;
    private Boolean secondaryBase;
    private Boolean disabled;
}
