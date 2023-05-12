package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestRegionList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestRegion> regions;
}
