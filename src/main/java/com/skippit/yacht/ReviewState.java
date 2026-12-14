package com.skippit.yacht;

public enum ReviewState {
    DRAFT,
    PENDING,
    APPROVED,
    REJECTED,
    WITHDRAWN;

    public boolean isOpen() {
        return this == DRAFT || this == PENDING || this == REJECTED;
    }

    public boolean isEditable() {
        return this == DRAFT || this == REJECTED;
    }
}
