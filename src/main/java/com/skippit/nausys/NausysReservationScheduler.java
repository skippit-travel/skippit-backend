package com.skippit.nausys;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "skippit.nausys.reservations.enabled", havingValue = "true")
public class NausysReservationScheduler {
    private final NausysFacade nausysFacade;

    public NausysReservationScheduler(NausysFacade nausysFacade) {
        this.nausysFacade = nausysFacade;
    }

    @Scheduled(fixedRateString = "${skippit.nausys.reservations.interval}")
    public void sync() {
        nausysFacade.syncReservations();
    }
}
