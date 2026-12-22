package com.skippit.payment;

public enum PaymentState {
    AUTHORIZED,
    CAPTURED,
    SETTLED,
    UNPAID;

    public boolean isCharged() {
        return this != AUTHORIZED && this != UNPAID;
    }
}
