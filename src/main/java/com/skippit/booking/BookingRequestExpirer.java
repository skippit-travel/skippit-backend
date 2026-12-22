package com.skippit.booking;

import com.skippit.config.SkippitProperties;
import com.skippit.payment.CheckoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

@Component
public class BookingRequestExpirer {
    private final Logger logger = LoggerFactory.getLogger(BookingRequestExpirer.class);

    private final BookingService bookingService;
    private final CheckoutService checkoutService;
    private final Duration age;
    private final Duration unpaidInstantAge;

    public BookingRequestExpirer(BookingService bookingService, CheckoutService checkoutService, SkippitProperties skippitProperties) {
        this.bookingService = bookingService;
        this.checkoutService = checkoutService;
        this.age = skippitProperties.getBooking().getRequestExpiry().getAge();
        this.unpaidInstantAge = skippitProperties.getBooking().getRequestExpiry().getUnpaidInstantAge();
    }

    @Scheduled(fixedDelayString = "${skippit.booking.request-expiry.check-interval}")
    public void expireRequests() {
        expire(bookingService.findUnansweredRequestIds(age), id -> bookingService.expireRequest(id, age));
    }

    @Scheduled(fixedDelayString = "${skippit.booking.request-expiry.check-interval}")
    public void expireUnpaidInstantBookings() {
        expire(bookingService.findUnpaidInstantIds(unpaidInstantAge), id -> checkoutService.expireUnpaidInstant(id, unpaidInstantAge));
    }

    @Scheduled(fixedDelayString = "${skippit.booking.request-expiry.check-interval}")
    public void expireUnpaidApprovals() {
        expire(bookingService.findOverduePaymentIds(), checkoutService::expireUnpaidApproval);
    }

    private void expire(List<Long> bookingIds, Consumer<Long> expire) {
        for (Long id : bookingIds) {
            try {
                expire.accept(id);
            }
            catch (RuntimeException e) {
                logger.error("Could not expire booking {}", id, e);
            }
        }
    }
}
