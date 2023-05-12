package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestRegion {
    private Long id;
    private NAUSYS_RestInternationalText name;
    private Long countryId;
}
