package com.skippit.utils.booking;

import com.skippit.service.admin.SkippitSettingsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CancellationUtils {
    public static SkippitSettingsService skippitSettingsService;

    private CancellationUtils(SkippitSettingsService skippitSettingsService) {
        CancellationUtils.skippitSettingsService = skippitSettingsService;
    }

    public static LocalDate calculateFullRefundDate(LocalDate bookingDate) {
        if (bookingDate == null) return null;
        return CancellationUtils.skippitSettingsService.calculateFullRefundDate(bookingDate);
    }

    public static LocalDate calculatePartialRefundDate(LocalDate bookingDate) {
        if (bookingDate == null) return null;
        return CancellationUtils.skippitSettingsService.calculatePartialRefundDate(bookingDate);
    }
}
