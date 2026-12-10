package com.skippit.availability;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AvailabilityDateResponse(Long id, LocalDate date, Integer amount, Integer discount, Integer amountFinal) {
    public static AvailabilityDateResponse from(AvailabilityDate date) {
        return new AvailabilityDateResponse(
                date.getId(),
                date.getDate(),
                date.getAmount(),
                date.getDiscount(),
                date.finalAmount()
        );
    }
}
