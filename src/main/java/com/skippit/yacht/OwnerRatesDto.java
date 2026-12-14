package com.skippit.yacht;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record OwnerRatesDto(@NotNull LocalDate from, @NotNull LocalDate to, @NotNull @Min(1) Integer amount) {
}
