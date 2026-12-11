package com.skippit.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtList implements NAUSYS_RestList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestYacht> yachts;
    private List<Long> yachtIDs;
}
