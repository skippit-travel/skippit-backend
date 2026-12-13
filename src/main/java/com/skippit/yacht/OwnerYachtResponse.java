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
        @NotNull @JsonInclude List<Equipment> equipment,
        @NotNull @JsonInclude List<Photo> photos,
        @NotNull @JsonInclude List<Schedule> schedules,
        @NotNull @JsonInclude List<Rate> rates,
        Integer minDays,
        Integer maxDays,
        @NotNull @JsonInclude List<Block> blocks,
        @NotNull List<ListingSourceResponse> sources,
        @NotNull Boolean identityEditable,
        ListingPause paused,
        ListingReview flag,
        @NotNull Boolean sellable,
        @NotNull @JsonInclude List<String> missing,
        OwnerReviewSummaryResponse review,
        OwnerReviewSummaryResponse identityReview
) {
    public record Equipment(@NotNull Long id, Integer quantity) {}

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Photo(Long id, @NotNull ImageResponse image, @NotNull Boolean remote) {}

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Schedule(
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

    public record Rate(@NotNull LocalDate from, @NotNull LocalDate to, @NotNull Integer amount) {}

    public record Block(@NotNull Long id, @NotNull LocalDate from, @NotNull LocalDate to) {}
}
