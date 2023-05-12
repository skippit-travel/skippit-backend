package com.tnt.skipper.nausys.dto;

import lombok.Data;

@Data
public class NAUSYS_RestYachtModel {
    private Long id;
    private String name;
    private Long yachtCategoryId;
    private Long yachtBuilderId;
    private Float loa;
    private Float beam;
    private Float draft;
    private Integer cabins;
    private Integer wc;
    private Integer waterTank;
    private Integer fuelTank;
    private Integer displacement;
}
