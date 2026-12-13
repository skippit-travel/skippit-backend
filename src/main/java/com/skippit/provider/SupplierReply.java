package com.skippit.provider;

import java.time.LocalDateTime;

public record SupplierReply(SupplierStatus status, String reference, LocalDateTime deadline, boolean canConfirm, String evidence) {
    public boolean holds() {
        return status == SupplierStatus.HELD || status == SupplierStatus.NEEDS_APPROVAL;
    }
}
