package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtDepartureResponse(
        @NotNull PlaceResponse departure,
        PlaceResponse returnPoint,
        LocalDate validFrom,
        LocalDate validTo,
        List<DayOfWeek> checkInDays,
        List<DayOfWeek> checkOutDays,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Integer minNights,
        @NotNull @JsonInclude Boolean weeklyRates
) {
    public static YachtDepartureResponse from(YachtSchedule schedule, PlaceTree tree, Locale locale) {
        return new YachtDepartureResponse(
                tree.response(schedule.getDeparture().getId(), locale),
                schedule.getReturnPoint() == null ? null : tree.response(schedule.getReturnPoint().getId(), locale),
                schedule.getValidFrom(),
                schedule.getValidTo(),
                sorted(schedule.getCheckInDays()),
                sorted(schedule.getCheckOutDays()),
                schedule.getCheckInTime(),
                schedule.getCheckOutTime(),
                schedule.getMinNights(),
                schedule.isWeeklyRates()
        );
    }

    private static List<DayOfWeek> sorted(Set<DayOfWeek> days) {
        return days.stream().sorted().toList();
    }
}
