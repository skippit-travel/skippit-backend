package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestCharterBaseList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestCharterBase> bases;
}
