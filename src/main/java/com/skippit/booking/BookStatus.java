package com.skippit.booking;

public enum BookStatus {
    APPROVAL_PENDING,
    APPROVED,
    REJECTED,
    CANCELED;

    public boolean canChangeTo(BookStatus next) {
        return switch (this) {
            case APPROVAL_PENDING -> next != APPROVAL_PENDING;
            case APPROVED -> next == CANCELED;
            case REJECTED, CANCELED -> false;
        };
    }
}
