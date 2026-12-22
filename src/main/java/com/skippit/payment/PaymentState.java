package com.skippit.payment;

public enum PaymentState {
    AUTHORIZED,
    CAPTURED,
    UNPAID;

    public boolean isCharged() {
        return this != AUTHORIZED && this != UNPAID;
    }
}
