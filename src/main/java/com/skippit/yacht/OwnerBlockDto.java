package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record OwnerBlockDto(@NotNull LocalDate from, @NotNull LocalDate to) {
}
