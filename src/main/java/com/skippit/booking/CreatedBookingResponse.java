package com.skippit.booking;

import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record CreatedBookingResponse(@NotNull Long bookingId, @Nullable Boolean skipPayment, @Nullable Boolean requireApproval) {
}
