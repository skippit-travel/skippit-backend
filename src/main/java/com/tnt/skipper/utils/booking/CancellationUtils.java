package com.tnt.skipper.utils.booking;

import com.tnt.skipper.service.admin.SkippitSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service(CancellationUtils.SPRING_KEY)
public class CancellationUtils {
    public static final String SPRING_KEY = "com.tnt.skipper.utils.booking.CancellationUtils";

    public static SkippitSettingsService skippitSettingsService;

    /**
     * Constructor
     *
     * @param skippitSettingsService SkippitSettingsService
     */
    @Autowired
    private CancellationUtils(SkippitSettingsService skippitSettingsService) {
        CancellationUtils.skippitSettingsService = skippitSettingsService;
    }

    /**
     * Calculates the full refund date for a booking based on the booking date.
     *
     * @param bookingDate the date of the booking
     * @return LocalDate
     */
    public static LocalDate calculateFullRefundDate(LocalDate bookingDate) {
        if (bookingDate == null) return null;
        return CancellationUtils.skippitSettingsService.calculateFullRefundDate(bookingDate);
    }

    /**
     * Calculates the partial refund date for a booking based on the booking date.
     *
     * @param bookingDate the date of the booking
     * @return LocalDate
     */
    public static LocalDate calculatePartialRefundDate(LocalDate bookingDate) {
        if (bookingDate == null) return null;
        return CancellationUtils.skippitSettingsService.calculatePartialRefundDate(bookingDate);
    }
}
