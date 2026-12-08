package com.skippit.nausys.service;

import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.nausys.CloneSyncService;
import com.skippit.nausys.MigrateSyncService;
import com.skippit.nausys.NausysClient;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.model.*;
import com.skippit.service.admin.NausysSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysClient nausysClient;
    private final CloneSyncService cloneSyncService;
    private final NausysSyncService nausysSyncService;
    private final MigrateSyncService migrateSyncService;
    private final CharterCompanyService charterCompanyService;

    public NausysFacade(
            NausysClient nausysClient,
            CloneSyncService cloneSyncService,
            NausysSyncService nausysSyncService,
            MigrateSyncService migrateSyncService,
            CharterCompanyService charterCompanyService
    ) {
        this.nausysClient = nausysClient;
        this.cloneSyncService = cloneSyncService;
        this.nausysSyncService = nausysSyncService;
        this.migrateSyncService = migrateSyncService;
        this.charterCompanyService = charterCompanyService;
    }

    public void syncCharterBases() {
        NAUSYS_RestCharterBaseList restCharterBaseList = nausysClient.post("/charterBases", NAUSYS_RestCharterBaseList.class);
        cloneSyncService.syncCharterBases(restCharterBaseList);
        logger.info("Finished charterBases sync");
    }

    public void syncSailTypes() {
        NAUSYS_RestSailTypeList restSailTypeList = nausysClient.post("/sailTypes", NAUSYS_RestSailTypeList.class);
        cloneSyncService.syncSailTypes(restSailTypeList);
        logger.info("Finished sailTypes sync");
    }

    public void syncSteeringTypes() {
        NAUSYS_RestSteeringTypeList restSteeringTypeList = nausysClient.post("/steeringTypes", NAUSYS_RestSteeringTypeList.class);
        cloneSyncService.syncSteeringTypes(restSteeringTypeList);
        logger.info("Finished steeringTypes sync");
    }

    public void syncCountries() {
        NAUSYS_RestCountryList restCountryList = nausysClient.post("/countries", NAUSYS_RestCountryList.class);
        cloneSyncService.syncCountries(restCountryList);
        logger.info("Finished countries sync");
    }

    public void syncPriceMeasures() {
        NAUSYS_RestPriceMeasureList restPriceMeasureList = nausysClient.post("/priceMeasures", NAUSYS_RestPriceMeasureList.class);
        cloneSyncService.syncPriceMeasures(restPriceMeasureList);
        logger.info("Finished priceMeasures sync");
    }

    public void syncRegions() {
        NAUSYS_RestRegionList restRegionList = nausysClient.post("/regions", NAUSYS_RestRegionList.class);
        cloneSyncService.syncRegions(restRegionList);
        logger.info("Finished regions sync");
    }

    public void syncLocations() {
        NAUSYS_RestLocationList restLocationList = nausysClient.post("/locations", NAUSYS_RestLocationList.class);
        cloneSyncService.syncLocations(restLocationList);
        logger.info("Finished locations sync");
    }

    public void syncYachtCategories() {
        NAUSYS_RestYachtCategoryList restYachtCategoryList = nausysClient.post("/yachtCategories", NAUSYS_RestYachtCategoryList.class);
        cloneSyncService.syncYachtCategories(restYachtCategoryList);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtBuilders() {
        NAUSYS_RestYachtBuilderList restYachtBuilderList = nausysClient.post("/yachtBuilders", NAUSYS_RestYachtBuilderList.class);
        cloneSyncService.syncYachtBuilders(restYachtBuilderList);
        logger.info("Finished yachtBuilders sync");
    }

    public void syncYachtModels() {
        NAUSYS_RestYachtModelList restYachtModelList = nausysClient.post("/yachtModels", NAUSYS_RestYachtModelList.class);
        cloneSyncService.syncYachtModels(restYachtModelList);
        logger.info("Finished yachtModels sync");
    }

    public void syncServices() {
        NAUSYS_RestServiceList restServiceList = nausysClient.post("/services", NAUSYS_RestServiceList.class);
        cloneSyncService.syncServices(restServiceList);
        logger.info("Finished services sync");
    }

    public void syncEquipmentCategories() {
        NAUSYS_RestEquipmentCategoryList restEquipmentCategoryList = nausysClient.post("/equipmentCategories", NAUSYS_RestEquipmentCategoryList.class);
        cloneSyncService.syncEquipmentCategories(restEquipmentCategoryList);
        logger.info("Finished equipmentCategories sync");
    }

    public void syncEquipment() {
        NAUSYS_RestEquipmentList restEquipmentList = nausysClient.post("/equipment", NAUSYS_RestEquipmentList.class);
        cloneSyncService.syncEquipment(restEquipmentList);
        logger.info("Finished equipment sync");
    }

    public void syncCharterCompanies() {
        NAUSYS_RestCharterCompanyList restCharterCompanyList = nausysClient.post("/charterCompanies", NAUSYS_RestCharterCompanyList.class);
        cloneSyncService.syncCharterCompanies(restCharterCompanyList);
        logger.info("Finished charterCompanies sync");
    }

    public void syncSeasons() {
        NAUSYS_RestSeasonList restSeasonList = nausysClient.post("/seasons", NAUSYS_RestSeasonList.class);
        cloneSyncService.syncSeasons(restSeasonList);
        logger.info("Finished seasons sync");
    }

    public NausysSync syncYachts() {
        charterCompanyService.findAll()
                .stream()
                .map(CharterCompany::getId)
                .forEach(companyId -> {
                    NAUSYS_RestYachtList restYachtList = nausysClient.post("/yachts/{charterCompanyId}", NAUSYS_RestYachtList.class, companyId);

                    cloneSyncService.syncYachts(restYachtList);
                    migrateSyncService.syncYachts(restYachtList);
                });

        logger.info("Finished yachts sync");
        return nausysSyncService.logYachtsSync();
    }

    public NausysSync syncCommons() {
        syncCountries();
        syncRegions();
        syncLocations();
        syncPriceMeasures();

        syncSailTypes();
        syncSteeringTypes();

        syncYachtCategories();
        syncYachtBuilders();
        syncYachtModels();

        syncServices();
        syncEquipmentCategories();
        syncEquipment();

        syncCharterCompanies();
        syncCharterBases();
        syncSeasons();

        logger.info("Finished commons sync");
        return nausysSyncService.logCommonsSync();
    }

    public NausysSync sync(NausysSyncType type) {
        return switch (type) {
            case COMMONS -> syncCommons();
            case YACHTS -> syncYachts();
        };
    }
}
