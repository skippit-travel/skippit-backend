package com.skippit.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AvailabilityDateResponse(@NotNull Long id, @NotNull LocalDate date, @NotNull Integer amount, Integer discount, @NotNull Integer amountFinal) {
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
