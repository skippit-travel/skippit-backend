package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.OfferResponse;
import com.skippit.location.PlaceResponse;
import com.skippit.product.ProductType;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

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
        @NotNull PlaceResponse departure,
        List<EquipmentResponse> equipment,
        OfferResponse offer
) {
    public static YachtDetailsResponse from(Yacht yacht, YachtSchedule schedule, PlaceResponse departure, OfferResponse offer, MediaUrls mediaUrls) {
        Vessel vessel = yacht.getVessel();
        return new YachtDetailsResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getDiscriminator(),
                vessel.getName(),
                vessel.getDraught(),
                vessel.getEnginePower(),
                vessel.getFuelTank(),
                vessel.getWaterTank(),
                vessel.getWc(),
                vessel.getCabins(),
                vessel.getBerths(),
                yacht.getMaxPersons(),
                schedule.getCheckInTime(),
                schedule.getCheckOutTime(),
                sorted(schedule.getCheckInDays()),
                sorted(schedule.getCheckOutDays()),
                YachtPhotos.all(yacht, mediaUrls),
                vessel.getModel() == null ? null : YachtModelResponse.from(vessel.getModel()),
                vessel.getSailType() == null ? null : SailTypeResponse.from(vessel.getSailType()),
                vessel.getSteeringType() == null ? null : SteeringTypeResponse.from(vessel.getSteeringType()),
                departure,
                vessel.getEquipment().stream().map(item -> EquipmentResponse.from(item.getEquipment())).toList(),
                offer
        );
    }

    private static List<DayOfWeek> sorted(Set<DayOfWeek> days) {
        return days.stream().sorted(Comparator.naturalOrder()).toList();
    }
}
