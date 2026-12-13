package com.skippit.yacht;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public record OwnerScheduleDto(
        LocalDate validFrom,
        LocalDate validTo,
        @NotNull @Pattern(regexp = GeoRef.PATTERN) String departure,
        @NotNull LocalTime checkInTime,
        @NotNull LocalTime checkOutTime,
        @NotNull Set<@NotNull DayOfWeek> checkInDays,
        @NotNull Set<@NotNull DayOfWeek> checkOutDays,
        @Min(1) Integer minNights,
        boolean weeklyRates
) {
}
