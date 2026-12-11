package com.skippit.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingRefunder {
    private final Logger logger = LoggerFactory.getLogger(BookingRefunder.class);

    private final BookingService bookingService;

    public BookingRefunder(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(fixedDelayString = "${skippit.booking.refund.check-interval}")
    public void refundBookings() {
        for (Long id : bookingService.findAwaitingRefundIds()) {
            try {
                bookingService.refund(id);
            }
            catch (RuntimeException e) {
                logger.error("Could not refund booking {}", id, e);
            }
        }
    }
}
