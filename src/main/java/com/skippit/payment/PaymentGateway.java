package com.skippit.payment;

import java.util.Optional;

public interface PaymentGateway {
    String clientToken();

    Optional<Payment> findEarlier(PaymentRequest request);

    Payment hold(PaymentRequest request);

    Payment charge(PaymentRequest request);

    void chargeHeld(String paymentId);

    void release(String paymentId);

    boolean refundOnce(String paymentId, int amount);

    PaymentState state(String paymentId);
}
