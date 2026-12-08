package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageResponse;
import com.skippit.dto.location.LocationResponse;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.yacht.Yacht;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtDetailsResponse(
        Long id,
        LocalDateTime insertedAt,
        ProductType type,
        String name,
        Float draught,
        Float enginePower,
        Integer fuelTank,
        Integer waterTank,
        Integer wc,
        Integer cabins,
        Integer berths,
        Integer maxPersons,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        List<DayOfWeek> checkInDays,
        List<DayOfWeek> checkOutDays,
        List<ImageResponse> images,
        YachtModelResponse model,
        SailTypeResponse sailType,
        SteeringTypeResponse steeringType,
        LocationResponse location,
        List<EquipmentResponse> equipment
) {
    public static YachtDetailsResponse from(Yacht yacht) {
        return new YachtDetailsResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getDiscriminator(),
                yacht.getName(),
                yacht.getDraught(),
                yacht.getEnginePower(),
                yacht.getFuelTank(),
                yacht.getWaterTank(),
                yacht.getWc(),
                yacht.getCabins(),
                yacht.getBerths(),
                yacht.getMaxPersons(),
                yacht.getCheckInTime(),
                yacht.getCheckOutTime(),
                yacht.getCheckInDays(),
                yacht.getCheckOutDays(),
                yacht.getImages().stream().map(image -> ImageResponse.fromNausys(image.getSrc())).toList(),
                YachtModelResponse.from(yacht.getModel()),
                SailTypeResponse.from(yacht.getSailType()),
                SteeringTypeResponse.from(yacht.getSteeringType()),
                LocationResponse.from(yacht.getLocation(), Locale.ENGLISH),
                yacht.getEquipment().stream().map(EquipmentResponse::from).toList()
        );
    }
}
