package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.location.LocationResponse;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OverviewParams(LocalDate from, LocalDate to, Integer guests, LocationResponse departure) {
}
