package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestCountry {
    private Long id;
    private String code;
    private String code2;
    private NAUSYS_RestInternationalText name;
}
