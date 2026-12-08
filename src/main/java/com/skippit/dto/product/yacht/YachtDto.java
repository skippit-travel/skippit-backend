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

    private List<YachtPriceDto> prices;
    private List<YachtOptionDto> extraServices;
    private List<YachtOptionDto> extraEquipment;
}
