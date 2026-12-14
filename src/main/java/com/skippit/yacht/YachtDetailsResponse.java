package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.product.ProductType;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtDetailsResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull ProductType type,
        @NotNull String name,
        String description,
        Float draught,
        Float enginePower,
        Integer fuelTank,
        Integer waterTank,
        Integer wc,
        Integer cabins,
        Integer berths,
        Integer maxPersons,
        @NotNull CharterType charterType,
        YachtCategoryResponse category,
        List<ImageResponse> images,
        YachtModelResponse model,
        SailTypeResponse sailType,
        SteeringTypeResponse steeringType,
        List<EquipmentResponse> equipment,
        @NotNull @JsonInclude List<YachtDepartureResponse> departures,
        List<YachtTripResponse> trips
) {
    public static YachtDetailsResponse from(Yacht yacht, List<YachtDepartureResponse> departures, List<YachtTripResponse> trips, MediaUrls mediaUrls, Locale locale) {
        Vessel vessel = yacht.getVessel();
        return new YachtDetailsResponse(
                yacht.getId(),
                yacht.getInsertedAt(),
                yacht.getDiscriminator(),
                vessel.getName(),
                yacht.getDescription() == null ? null : yacht.getDescription().get(locale),
                vessel.getDraught(),
                vessel.getEnginePower(),
                vessel.getFuelTank(),
                vessel.getWaterTank(),
                vessel.getWc(),
                vessel.getCabins(),
                vessel.getBerths(),
                yacht.getMaxPersons(),
                yacht.getCharterType(),
                vessel.getModel() == null ? null : YachtCategoryResponse.from(vessel.getModel().getCategory(), locale),
                YachtPhotos.all(yacht, mediaUrls),
                vessel.getModel() == null ? null : YachtModelResponse.from(vessel.getModel(), locale),
                vessel.getSailType() == null ? null : SailTypeResponse.from(vessel.getSailType()),
                vessel.getSteeringType() == null ? null : SteeringTypeResponse.from(vessel.getSteeringType()),
                vessel.getEquipment().stream().map(item -> EquipmentResponse.from(item.getEquipment())).toList(),
                departures,
                trips
        );
    }
}
