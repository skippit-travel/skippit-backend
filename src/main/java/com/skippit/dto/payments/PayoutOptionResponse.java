package com.skippit.dto.payments;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.settings.PayoutOption;
import com.skippit.model.settings.PayoutType;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PayoutOptionResponse(Long id, PayoutType type, String holderName, String bankName, String swift, String iban) {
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
