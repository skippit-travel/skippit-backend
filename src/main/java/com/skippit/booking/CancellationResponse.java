package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CancellationResponse(@NotNull LocalDate fullRefundDate, @NotNull LocalDate partialRefundDate, @NotNull Integer partialRefundPercent) {
    public static CancellationResponse from(Cancellation cancellation) {
        if (cancellation == null) return null;
        return new CancellationResponse(cancellation.getFullRefundDate(), cancellation.getPartialRefundDate(), cancellation.getPartialRefundPercent());
    }
}
