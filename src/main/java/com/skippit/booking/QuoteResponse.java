package com.skippit.booking;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record QuoteResponse(@NotNull UUID id, @NotNull LocalDateTime expiresAt) {
    public static QuoteResponse from(Quote quote) {
        if (quote == null) return null;
        return new QuoteResponse(quote.getId(), quote.getExpiresAt());
    }
}
