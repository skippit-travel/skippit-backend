package com.skippit.location;

import jakarta.validation.constraints.NotNull;

public record GeoImpact(@NotNull Integer places, @NotNull Integer crew, @NotNull Integer yachts, @NotNull Integer upcomingBookings) {
}
