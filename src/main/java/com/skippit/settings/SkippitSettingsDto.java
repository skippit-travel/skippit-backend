package com.skippit.settings;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SkippitSettingsDto(
        @NotNull Integer vat,
        @NotNull Integer commission,
        @NotNull CommissionType commissionType,
        @NotNull Boolean skipPayment,
        LocalDate highSeasonDateFrom,
        LocalDate highSeasonDateTo,
        @NotNull Integer lowSeasonFullRefundDays,
        @NotNull Integer lowSeasonPartialRefundDays,
        @NotNull Integer highSeasonFullRefundDays,
        @NotNull Integer highSeasonPartialRefundDays,
        @Min(0) @Max(100) Integer partialRefundPercent,
        @Min(0) Integer payoutDelayDays
) {
}
