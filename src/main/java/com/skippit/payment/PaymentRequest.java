package com.skippit.payment;

import com.skippit.booking.Booking;

import java.time.LocalDateTime;

public record PaymentRequest(Long bookingId, LocalDateTime bookedAt, int amount, String cardNonce) {
    public static PaymentRequest of(Booking booking, String cardNonce) {
        return new PaymentRequest(booking.getId(), booking.getInsertedAt(), booking.getOffer().getTotal(), cardNonce);
    }
}
