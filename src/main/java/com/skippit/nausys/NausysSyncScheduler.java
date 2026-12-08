package com.skippit.nausys;

import com.skippit.nausys.service.NausysFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "skippit.nausys.scheduler.enabled", havingValue = "true")
public class NausysSyncScheduler {
    private static final Logger logger = LoggerFactory.getLogger(NausysSyncScheduler.class);
    private final NausysFacade nausysFacade;

    public NausysSyncScheduler(NausysFacade nausysFacade) {
        this.nausysFacade = nausysFacade;
    }

    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void sync() {
        logger.info("Nausys sync starting");
        nausysFacade.syncCountries();
        nausysFacade.syncRegions();
        nausysFacade.syncLocations();
        nausysFacade.syncPriceMeasures();

        nausysFacade.syncSailTypes();
        nausysFacade.syncSteeringTypes();

        nausysFacade.syncYachtCategories();
        nausysFacade.syncYachtBuilders();
        nausysFacade.syncYachtModels();

        nausysFacade.syncServices();
        nausysFacade.syncEquipmentCategories();
        nausysFacade.syncEquipment();

        nausysFacade.syncCharterCompanies();
        nausysFacade.syncCharterBases();
        nausysFacade.syncSeasons();
        nausysFacade.syncYachts();
        logger.info("Nausys sync completed");
    }
}
