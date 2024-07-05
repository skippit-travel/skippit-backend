package com.tnt.skipper.utils.booking;

import com.tnt.skipper.service.admin.SkippitSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service(BookingUtils.SPRING_KEY)
public class BookingUtils {
    public static final String SPRING_KEY = "com.tnt.skipper.utils.booking.SkippitSettingsUtils";

    public static SkippitSettingsService skippitSettingsService;

    /**
     * Constructor
     *
     * @param skippitSettingsService SkippitSettingsService
     */
    @Autowired
    private BookingUtils(SkippitSettingsService skippitSettingsService) {
        BookingUtils.skippitSettingsService = skippitSettingsService;
    }

    /**
     * Determines if a given booking date falls within the high season.
     *
     * @param bookingDate the date of the booking
     * @return boolean
     */
    public static boolean isHighSeason(LocalDate bookingDate) {
        if (bookingDate == null) return false;
        return CancellationUtils.skippitSettingsService.isHighSeason(bookingDate);
    }
}
