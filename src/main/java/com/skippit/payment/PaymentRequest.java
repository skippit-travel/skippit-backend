package com.skippit.payment;

import com.skippit.booking.Booking;

import java.time.LocalDateTime;
import java.util.List;

public record PaymentRequest(Long bookingId, LocalDateTime bookedAt, int amount, String failedPaymentId, String cardNonce) {
    public static PaymentRequest of(List<Booking> sides, String cardNonce) {
        Booking first = sides.getFirst();
        return new PaymentRequest(first.getId(), first.getInsertedAt(), Booking.total(sides), first.getFailedBraintreeId(), cardNonce);
    }
}
