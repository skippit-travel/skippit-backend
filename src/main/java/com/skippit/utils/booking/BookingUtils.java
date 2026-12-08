package com.skippit.utils.booking;

import com.skippit.service.admin.SkippitSettingsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class BookingUtils {
    public static SkippitSettingsService skippitSettingsService;

    private BookingUtils(SkippitSettingsService skippitSettingsService) {
        BookingUtils.skippitSettingsService = skippitSettingsService;
    }

    public static boolean isHighSeason(LocalDate bookingDate) {
        if (bookingDate == null) return false;
        return CancellationUtils.skippitSettingsService.isHighSeason(bookingDate);
    }
}
