package com.skippit.nausys;

import com.skippit.nausys.service.NausysFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "skippit.nausys.scheduler.enabled", havingValue = "true")
public class NausysSyncScheduler implements SchedulingConfigurer {
    private static final Logger logger = LoggerFactory.getLogger(NausysSyncScheduler.class);
    private final NausysFacade nausysFacade;

    public NausysSyncScheduler(NausysFacade nausysFacade) {
        this.nausysFacade = nausysFacade;
    }

    // Without its own scheduler the sync would run on the STOMP broker's heartbeat scheduler.
    @Override
    public void configureTasks(ScheduledTaskRegistrar registrar) {
        registrar.setScheduler(Executors.newSingleThreadScheduledExecutor());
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
