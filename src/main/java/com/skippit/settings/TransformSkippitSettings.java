package com.skippit.settings;

public class TransformSkippitSettings {
    private TransformSkippitSettings() {}

    public static void copyFromDto(SkippitSettings settings, SkippitSettingsDto dto) {
        settings.setVat(dto.vat());
        settings.setCommission(dto.commission());
        settings.setCommissionType(dto.commissionType());
        settings.setSkipPayment(dto.skipPayment());
        settings.setHighSeasonDateFrom(dto.highSeasonDateFrom());
        settings.setHighSeasonDateTo(dto.highSeasonDateTo());
        settings.setLowSeasonFullRefundDays(dto.lowSeasonFullRefundDays());
        settings.setLowSeasonPartialRefundDays(dto.lowSeasonPartialRefundDays());
        settings.setHighSeasonFullRefundDays(dto.highSeasonFullRefundDays());
        settings.setHighSeasonPartialRefundDays(dto.highSeasonPartialRefundDays());
        if (dto.partialRefundPercent() != null) {
            settings.setPartialRefundPercent(dto.partialRefundPercent());
        }
        if (dto.payoutDelayDays() != null) {
            settings.setPayoutDelayDays(dto.payoutDelayDays());
        }
    }
}
