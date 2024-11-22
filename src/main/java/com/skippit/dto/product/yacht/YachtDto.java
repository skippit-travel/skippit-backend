package com.skippit.dto.product.yacht;

import com.skippit.dto.file.ImageDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.product.CharterBaseDto;
import com.skippit.dto.product.ProductDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtDto extends ProductDto {
    private String name;

    private Float draught;
    private Float enginePower;
    private Integer fuelTank;
    private Integer waterTank;

    private Integer wc;
    private Integer cabins;
    private Integer berths;
    private Integer maxPersons;

    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private List<DayOfWeek> checkInDays;
    private List<DayOfWeek> checkOutDays;

    private ImageDto image;
    private List<ImageDto> images;

    private YachtModelDto model;
    private CharterBaseDto base;
    private SailTypeDto sailType;
    private CharterCompanyDto company;
    private SteeringTypeDto steeringType;

    private LocationDto location;

    private List<EquipmentDto> equipment;



    // TODO: possibly we don't need all prices but only for current date (or the searched date)
    private List<YachtPriceDto> prices;
    private List<YachtOptionDto> extraServices;
    private List<YachtOptionDto> extraEquipment;

//    private Integer wc;
//    private Integer cabins;
//    private Integer berths;
//    private Integer maxPersons;
//
//    private String mainImage;



//    private String name;
//    private String model;
//    private Long modelId;
//
//    // Rules
//    private LocalTime checkIn;
//    private LocalTime checkOut;
//    private String cancellationPolicy;
//
//    // Technical Specifications
//    private Float draught;
//    private Float beam;
//    private Float length;
//    private String engine;
//    private Integer fuelCapacity;
//    private Integer waterCapacity;
//    private String mainsailType;
//    private String genoaType;
//
//    // Capacity Specifications
//    private Integer berths;
//    private Integer cabins;
//    private Integer bathrooms;
//    private Integer minNumberOfPersons;
//    private Integer maxNumberOfPersons;
//
//    // Other
//    private BaseDto base;
//    private List<FileDto> images;
//    private List<YachtOptionDto> options;
//    private List<EquipmentCategoryDto> equipmentCategories;
}
