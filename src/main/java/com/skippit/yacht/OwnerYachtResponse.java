package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.location.PlaceResponse;
import com.skippit.storage.ImageResponse;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OwnerYachtResponse(
        @NotNull Long id,
        @NotNull Status status,
        @NotNull Integer revision,
        String name,
        Long category,
        String builder,
        String model,
        Integer cabins,
        Integer berths,
        Integer wc,
        Float draught,
        Float enginePower,
        Integer fuelTank,
        Integer waterTank,
        Long sailType,
        Long steeringType,
        Integer maxPersons,
        @NotNull CharterType charterType,
        String descriptionEn,
        String descriptionEl,
        @NotNull @JsonInclude List<OwnerYachtEquipment> equipment,
        @NotNull @JsonInclude List<OwnerYachtPhoto> photos,
        @NotNull @JsonInclude List<OwnerYachtSchedule> schedules,
        @NotNull @JsonInclude List<OwnerYachtRate> rates,
        Integer minDays,
        Integer maxDays,
        @NotNull @JsonInclude List<OwnerYachtBlock> blocks,
        @NotNull List<ListingSourceResponse> sources,
        @NotNull Boolean identityEditable,
        ListingPause paused,
        ListingReview flag,
        @NotNull Boolean sellable,
        @NotNull @JsonInclude List<String> missing,
        OwnerReviewSummaryResponse review,
        OwnerReviewSummaryResponse identityReview
) {
    public record OwnerYachtEquipment(@NotNull Long id, Integer quantity) {}

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record OwnerYachtPhoto(Long id, @NotNull ImageResponse image, @NotNull Boolean remote) {}

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record OwnerYachtSchedule(
            LocalDate validFrom,
            LocalDate validTo,
            @NotNull PlaceResponse departure,
            LocalTime checkInTime,
            LocalTime checkOutTime,
            @NotNull @JsonInclude Set<DayOfWeek> checkInDays,
            @NotNull @JsonInclude Set<DayOfWeek> checkOutDays,
            Integer minNights,
            @NotNull Boolean weeklyRates
    ) {}

    public record OwnerYachtRate(@NotNull LocalDate from, @NotNull LocalDate to, @NotNull Integer amount) {}

    public record OwnerYachtBlock(@NotNull Long id, @NotNull LocalDate from, @NotNull LocalDate to) {}
}
