package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYachtCategoryList {
    private String status;
    private Integer errorCode;
    private List<NAUSYS_RestYachtCategory> categories;
}
