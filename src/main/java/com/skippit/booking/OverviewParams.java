package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.PlaceResponse;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OverviewParams(@NotNull LocalDate from, @NotNull LocalDate to, Integer guests, PlaceResponse departure) {
}
