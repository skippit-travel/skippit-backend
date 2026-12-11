package com.skippit.payment;

import jakarta.validation.constraints.NotNull;

public record PayoutDto(@NotNull Integer amount, String iban) {
}
