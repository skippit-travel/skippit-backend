package com.skippit.booking;

import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record CreatedTripResponse(@NotNull Long yachtBookingId, @NotNull Long skipperBookingId, @Nullable Boolean skipPayment) {
}
