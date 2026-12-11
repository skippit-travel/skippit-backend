package com.skippit.payment;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PayoutOptionResponse(@NotNull Long id, @NotNull PayoutType type, @NotNull String holderName, @NotNull String bankName, @NotNull String swift, @NotNull String iban) {
    public static PayoutOptionResponse from(PayoutOption payout) {
        return new PayoutOptionResponse(
                payout.getId(),
                payout.getType(),
                payout.getHolderName(),
                payout.getBankName(),
                payout.getSwift(),
                payout.getIban()
        );
    }
}
