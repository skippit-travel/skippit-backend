package com.skippit.booking;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTripDto(
        @NotNull Long yacht,
        @NotNull Long skipper,
        @NotNull LocalDate from,
        @NotNull LocalDate to,
        @NotNull @Min(1) Integer guests,
        @NotNull UUID quote,
        String message
) {
}
