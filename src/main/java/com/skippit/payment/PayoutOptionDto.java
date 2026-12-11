package com.skippit.payment;

import com.skippit.common.IbanValidation;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record PayoutOptionDto(
        @NotNull PayoutType type,
        @NotEmpty String holderName,
        @NotEmpty String bankName,
        @NotEmpty String swift,
        @NotEmpty @IbanValidation String iban
) {
}
