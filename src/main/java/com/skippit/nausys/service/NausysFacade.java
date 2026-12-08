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

import java.util.function.Consumer;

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
        sync("countries", NAUSYS_RestCountryList.class, cloneSyncService::syncCountries);
        sync("regions", NAUSYS_RestRegionList.class, cloneSyncService::syncRegions);
        sync("locations", NAUSYS_RestLocationList.class, cloneSyncService::syncLocations);
        sync("priceMeasures", NAUSYS_RestPriceMeasureList.class, cloneSyncService::syncPriceMeasures);
        sync("sailTypes", NAUSYS_RestSailTypeList.class, cloneSyncService::syncSailTypes);
        sync("steeringTypes", NAUSYS_RestSteeringTypeList.class, cloneSyncService::syncSteeringTypes);
        sync("yachtCategories", NAUSYS_RestYachtCategoryList.class, cloneSyncService::syncYachtCategories);
        sync("yachtBuilders", NAUSYS_RestYachtBuilderList.class, cloneSyncService::syncYachtBuilders);
        sync("yachtModels", NAUSYS_RestYachtModelList.class, cloneSyncService::syncYachtModels);
        sync("services", NAUSYS_RestServiceList.class, cloneSyncService::syncServices);
        sync("equipmentCategories", NAUSYS_RestEquipmentCategoryList.class, cloneSyncService::syncEquipmentCategories);
        sync("equipment", NAUSYS_RestEquipmentList.class, cloneSyncService::syncEquipment);
        sync("charterCompanies", NAUSYS_RestCharterCompanyList.class, cloneSyncService::syncCharterCompanies);
        sync("charterBases", NAUSYS_RestCharterBaseList.class, cloneSyncService::syncCharterBases);
        sync("seasons", NAUSYS_RestSeasonList.class, cloneSyncService::syncSeasons);

        logger.info("Finished commons sync");
        return nausysSyncService.logCommonsSync();
    }

    private <T> void sync(String path, Class<T> responseType, Consumer<T> sync) {
        sync.accept(nausysClient.post("/" + path, responseType));
        logger.info("Finished {} sync", path);
    }

    public NausysSync sync(NausysSyncType type) {
        return switch (type) {
            case COMMONS -> syncCommons();
            case YACHTS -> syncYachts();
        };
    }
}
