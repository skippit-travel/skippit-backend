package com.skippit.availability;

import com.skippit.booking.OfferResponse;
import org.jspecify.annotations.Nullable;

public record AvailabilityCheckResponse(@Nullable OfferResponse offer) {
}
