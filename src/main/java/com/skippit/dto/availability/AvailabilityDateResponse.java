package com.skippit.dto.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.availability.AvailabilityDate;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AvailabilityDateResponse(Long id, LocalDate date, Integer amount, Integer discount, Integer amountFinal) {
    public static AvailabilityDateResponse from(AvailabilityDate date) {
        return new AvailabilityDateResponse(
                date.getId(),
                date.getDate(),
                date.getAmount(),
                date.getDiscount(),
                applyDiscount(date.getAmount(), date.getDiscount())
        );
    }

    private static Integer applyDiscount(Integer amount, Integer discount) {
        if (discount == null || discount == 0) return amount;
        return amount - amount * discount / 100;
    }
}
