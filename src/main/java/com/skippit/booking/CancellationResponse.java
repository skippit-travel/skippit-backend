package com.skippit.booking;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CancellationResponse(LocalDate fullRefundDate, LocalDate partialRefundDate) {
    public static CancellationResponse from(Cancellation cancellation) {
        if (cancellation == null) return null;
        return new CancellationResponse(cancellation.getFullRefundDate(), cancellation.getPartialRefundDate());
    }
}
