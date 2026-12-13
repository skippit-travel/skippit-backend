package com.skippit.booking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SupplierRecovery {
    private final SupplierWorkflow workflow;

    public SupplierRecovery(SupplierWorkflow workflow) {
        this.workflow = workflow;
    }

    @Scheduled(initialDelayString = "${skippit.booking.supplier-recovery.check-interval}", fixedDelayString = "${skippit.booking.supplier-recovery.check-interval}")
    public void recover() {
        workflow.recover();
    }
}
