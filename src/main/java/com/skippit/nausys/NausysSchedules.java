package com.skippit.nausys;

import com.skippit.provider.ConnectionJobs;
import com.skippit.provider.ImportTrigger;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NausysSchedules {
    @Component
    @ConditionalOnProperty(name = "skippit.nausys.scheduler.enabled", havingValue = "true")
    static class Catalogue {
        private final ConnectionJobs jobs;

        Catalogue(ConnectionJobs jobs) {
            this.jobs = jobs;
        }

        @Scheduled(cron = "${skippit.nausys.scheduler.cron}", zone = "${skippit.nausys.scheduler.zone}")
        void sync() {
            jobs.syncCatalogues(ImportTrigger.SCHEDULED);
        }
    }

    @Component
    @ConditionalOnProperty(name = "skippit.nausys.reservations.enabled", havingValue = "true")
    static class Occupancy {
        private final ConnectionJobs jobs;

        Occupancy(ConnectionJobs jobs) {
            this.jobs = jobs;
        }

        @Scheduled(fixedRateString = "${skippit.nausys.reservations.interval}", initialDelayString = "${skippit.nausys.reservations.interval}")
        void refresh() {
            jobs.refreshOccupancy();
        }
    }
}
