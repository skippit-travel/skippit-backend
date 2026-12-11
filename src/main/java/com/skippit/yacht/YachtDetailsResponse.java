package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.LocationResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.ImageResponse;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtDetailsResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull String name,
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
    public static YachtDetailsResponse from(Yacht yacht, Locale locale) {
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
                YachtModelResponse.from(yacht.getModel(), locale),
                SailTypeResponse.from(yacht.getSailType(), locale),
                SteeringTypeResponse.from(yacht.getSteeringType(), locale),
                LocationResponse.from(yacht.getLocation(), locale),
                yacht.getEquipment().stream().map(equipment -> EquipmentResponse.from(equipment, locale)).toList()
        );
    }
}
