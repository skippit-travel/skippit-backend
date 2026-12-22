package com.skippit.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentSettlementChecker {
    private final Logger logger = LoggerFactory.getLogger(PaymentSettlementChecker.class);

    private final BookingService bookingService;

    public PaymentSettlementChecker(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(fixedDelayString = "${skippit.booking.settlement.check-interval}")
    public void checkSettlements() {
        for (String paymentId : bookingService.findUnsettledPaymentIds()) {
            try {
                bookingService.checkSettlement(paymentId);
            }
            catch (RuntimeException e) {
                logger.error("Could not check the settlement of payment {}", paymentId, e);
            }
        }
    }
}
