package com.skippit.booking;

import com.skippit.product.ProductTeaserResponse;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

public record BookingOverviewResponse(
        @NotNull ProductTeaserResponse product,
        @Nullable OfferResponse offer,
        @NotNull CancellationResponse cancellation,
        @NotNull OverviewParams requestParams,
        @NotNull Boolean isHighSeason,
        @Nullable Boolean requireApproval,
        @Nullable QuoteResponse quote,
        @Nullable OfferResponse skipperOffer
) {
}
