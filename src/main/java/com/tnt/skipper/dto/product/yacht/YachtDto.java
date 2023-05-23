package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.commons.BaseDto;
import com.tnt.skipper.dto.file.FileDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.time.LocalTime;
import java.util.List;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtDto extends BaseModelDto {
//    private String name;
//
//    private Float beam;
//    private Float length;
//    private Float draught;
//
//    private Integer fuelTank;
//    private Integer waterTank;
//    private Integer wc;
//    private Integer cabins;
//    private Integer berths;
//    private Integer maxPersons;
//
//    private String mainImage;



    private String name;
    private String model;
    private Long modelId;

    // Rules
    private LocalTime checkIn;
    private LocalTime checkOut;
    private String cancellationPolicy;

    // Technical Specifications
    private Float draught;
    private Float beam;
    private Float length;
    private String engine;
    private Integer fuelCapacity;
    private Integer waterCapacity;
    private String mainsailType;
    private String genoaType;

    // Capacity Specifications
    private Integer berths;
    private Integer cabins;
    private Integer bathrooms;
    private Integer minNumberOfPersons;
    private Integer maxNumberOfPersons;

    // Other
    private BaseDto base;
    private List<FileDto> images;
    private List<YachtOptionDto> options;
    private List<EquipmentCategoryDto> equipmentCategories;
}
