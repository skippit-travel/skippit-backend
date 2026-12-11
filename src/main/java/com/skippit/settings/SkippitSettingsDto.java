package com.skippit.settings;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SkippitSettingsDto(
        @NotNull Integer vat,
        @NotNull Integer commission,
        CommissionType commissionType,
        @NotNull Boolean skipPayment,
        LocalDate highSeasonDateFrom,
        LocalDate highSeasonDateTo,
        @NotNull Integer lowSeasonFullRefundDays,
        @NotNull Integer lowSeasonPartialRefundDays,
        @NotNull Integer highSeasonFullRefundDays,
        @NotNull Integer highSeasonPartialRefundDays
) {
}
