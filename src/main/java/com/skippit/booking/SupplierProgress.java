package com.skippit.booking;

import java.util.EnumSet;
import java.util.Set;

public enum SupplierProgress {
    HOLDING,
    AWAITING_APPROVAL,
    HELD,
    AWAITING_OPERATOR,
    CONFIRMING,
    UNCERTAIN,
    CONFIRMED,
    RELEASING,
    CANCELLATION_REQUESTED,
    RELEASED,
    FAILED;

    public static final Set<SupplierProgress> OPEN = EnumSet.of(
            HOLDING, AWAITING_APPROVAL, HELD, AWAITING_OPERATOR, CONFIRMING, UNCERTAIN, RELEASING, CANCELLATION_REQUESTED);

    public BookingConfirmation confirmation() {
        return switch (this) {
            case CONFIRMED -> BookingConfirmation.CONFIRMED;
            case FAILED -> BookingConfirmation.FAILED;
            case RELEASING, CANCELLATION_REQUESTED, RELEASED -> BookingConfirmation.CANCELED;
            default -> BookingConfirmation.PENDING;
        };
    }
}
