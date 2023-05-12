package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestCountryStateList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestCountryState> countries;
}
