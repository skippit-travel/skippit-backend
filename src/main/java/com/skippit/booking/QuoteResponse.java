package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.provider.PriceBreakdown;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record QuoteResponse(
        @NotNull UUID id,
        @NotNull LocalDateTime expiresAt,
        @NotNull @JsonInclude Boolean live,
        PriceBreakdown breakdown,
        LocalTime checkInTime,
        LocalTime checkOutTime
) {
    public static QuoteResponse from(Quote quote) {
        if (quote == null) return null;
        return new QuoteResponse(quote.getId(), quote.getExpiresAt(), quote.isLive(), quote.getBreakdown(), quote.getCheckInTime(), quote.getCheckOutTime());
    }
}
