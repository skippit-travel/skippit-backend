package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record YachtCalendarResponse(@NotNull List<LocalDate> arrivals, @NotNull List<LocalDate> returns) {
}
