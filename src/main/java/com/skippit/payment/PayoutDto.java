package com.skippit.payment;

import jakarta.validation.constraints.NotNull;

public record PayoutDto(@NotNull Boolean paid, Integer amount, String iban) {
}
