package com.skippit.booking;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTripDto(
        @NotNull Long yacht,
        @NotNull Long skipper,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotNull @Min(1) Integer guests,
        @NotNull @Pattern(regexp = GeoRef.PATTERN) String departure,
        @NotNull UUID quote,
        String message
) {
}
