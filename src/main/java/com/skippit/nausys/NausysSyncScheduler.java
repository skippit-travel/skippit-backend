package com.skippit.nausys;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "skippit.nausys.scheduler.enabled", havingValue = "true")
public class NausysSyncScheduler {
    private static final Logger logger = LoggerFactory.getLogger(NausysSyncScheduler.class);
    private final NausysFacade nausysFacade;

    public NausysSyncScheduler(NausysFacade nausysFacade) {
        this.nausysFacade = nausysFacade;
    }

    @Scheduled(fixedRateString = "${skippit.nausys.scheduler.interval}")
    public void sync() {
        logger.info("Nausys sync starting");
        try {
            nausysFacade.syncCommons();
        }
        catch (RuntimeException e) {
            logger.error("Nausys commons sync failed", e);
        }
        nausysFacade.syncYachts();
        logger.info("Nausys sync completed");
    }
}
