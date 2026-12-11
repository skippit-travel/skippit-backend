package com.skippit.booking;

import com.skippit.config.SkippitProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class BookingRequestExpirer {
    private final Logger logger = LoggerFactory.getLogger(BookingRequestExpirer.class);

    private final BookingService bookingService;
    private final Duration age;

    public BookingRequestExpirer(BookingService bookingService, SkippitProperties skippitProperties) {
        this.bookingService = bookingService;
        this.age = skippitProperties.getBooking().getRequestExpiry().getAge();
    }

    @Scheduled(fixedDelayString = "${skippit.booking.request-expiry.check-interval}")
    public void expireRequests() {
        for (Long id : bookingService.findUnansweredRequestIds(age)) {
            try {
                bookingService.expireRequest(id, age);
            }
            catch (RuntimeException e) {
                logger.error("Could not expire booking request {}", id, e);
            }
        }
    }
}
