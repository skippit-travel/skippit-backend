package com.tnt.skipper.quartz;

import com.tnt.skipper.nausys.service.NausysFacade;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@DisallowConcurrentExecution
public class NausysSyncCommonsJob implements Job {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    // Constructor injection does not work properly inside Job
    @Autowired
    private NausysFacade nausysFacade;

    /**
     * Default constructor, needed by quartz to work.
     */
    public NausysSyncCommonsJob() {
        // Default constructor, needed by quartz to work
    }

    /**
     * @param context JobExecutionContext
     */
    @Override
    public void execute(JobExecutionContext context) {
        logger.info("Job ** {} ** starting @ {}", context.getJobDetail().getKey().getName(), context.getFireTime());
        nausysFacade.syncCountries();
        nausysFacade.syncRegions();
        nausysFacade.syncLocations();
        nausysFacade.syncCountryStates();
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
        logger.info("Job ** {} ** completed.  Next job scheduled @ {}", context.getJobDetail().getKey().getName(), context.getNextFireTime());
    }
}
