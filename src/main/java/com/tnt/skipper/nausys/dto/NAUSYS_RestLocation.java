package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestLocation {
    private Long id;
    private NAUSYS_RestInternationalText name;
    private Float lat;
    private Float lon;
    private Long regionId;
}
