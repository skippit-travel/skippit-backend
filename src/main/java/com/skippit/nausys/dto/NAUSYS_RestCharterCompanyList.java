package com.skippit.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestCharterCompanyList implements NAUSYS_RestList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestCharterCompany> companies;
}
