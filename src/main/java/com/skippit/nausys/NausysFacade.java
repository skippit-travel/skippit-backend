package com.skippit.nausys;

import com.skippit.nausys.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysClient nausysClient;
    private final YachtSyncService yachtSyncService;
    private final NausysSyncService nausysSyncService;
    private final CatalogueSyncService catalogueSyncService;

    public NausysFacade(
            NausysClient nausysClient,
            YachtSyncService yachtSyncService,
            NausysSyncService nausysSyncService,
            CatalogueSyncService catalogueSyncService
    ) {
        this.nausysClient = nausysClient;
        this.yachtSyncService = yachtSyncService;
        this.nausysSyncService = nausysSyncService;
        this.catalogueSyncService = catalogueSyncService;
    }

    public synchronized NausysSync syncYachts() {
        NAUSYS_RestCharterCompanyList companyList = nausysClient.post("/charterCompanies", NAUSYS_RestCharterCompanyList.class);
        List<NAUSYS_RestCharterCompany> companies = Optional.ofNullable(companyList).map(NAUSYS_RestCharterCompanyList::getCompanies).orElse(List.of());
        boolean allYachtsLoaded = companyList != null && "OK".equals(companyList.getStatus());
        Set<String> syncedNausysIds = new HashSet<>();
        for (NAUSYS_RestCharterCompany company : companies) {
            NAUSYS_RestYachtList yachtList = nausysClient.post("/yachts/{charterCompanyId}", NAUSYS_RestYachtList.class, company.getId());
            List<NAUSYS_RestYacht> yachts = yachtList == null || !"OK".equals(yachtList.getStatus()) ? null : yachtList.getYachts();
            if (yachts == null || yachts.isEmpty()) {
                logger.warn("Nausys returned no yachts for charter company {}", company.getId());
                allYachtsLoaded = false;
                continue;
            }
            yachtSyncService.syncYachts(yachts);
            yachts.forEach(yacht -> syncedNausysIds.add(yacht.getId().toString()));
        }

        if (allYachtsLoaded && !syncedNausysIds.isEmpty()) {
            yachtSyncService.retireYachtsMissingFrom(syncedNausysIds);
        } else {
            logger.warn("Skipped retiring Nausys yachts: the charter company list or a company's yacht list failed or was empty");
        }

        logger.info("Finished yachts sync");
        return nausysSyncService.logYachtsSync();
    }

    public NausysSync syncCommons() {
        sync("locations", NAUSYS_RestLocationList.class, NAUSYS_RestLocationList::getLocations, catalogueSyncService::syncLocations);
        sync("sailTypes", NAUSYS_RestSailTypeList.class, NAUSYS_RestSailTypeList::getSailTypes, catalogueSyncService::syncSailTypes);
        sync("steeringTypes", NAUSYS_RestSteeringTypeList.class, NAUSYS_RestSteeringTypeList::getSteeringTypes, catalogueSyncService::syncSteeringTypes);
        sync("yachtCategories", NAUSYS_RestYachtCategoryList.class, NAUSYS_RestYachtCategoryList::getCategories, catalogueSyncService::syncYachtCategories);
        sync("yachtBuilders", NAUSYS_RestYachtBuilderList.class, NAUSYS_RestYachtBuilderList::getBuilders, catalogueSyncService::syncYachtBuilders);
        sync("yachtModels", NAUSYS_RestYachtModelList.class, NAUSYS_RestYachtModelList::getModels, catalogueSyncService::syncYachtModels);
        sync("equipmentCategories", NAUSYS_RestEquipmentCategoryList.class, NAUSYS_RestEquipmentCategoryList::getEquipmentCategories, catalogueSyncService::syncEquipmentCategories);
        sync("equipment", NAUSYS_RestEquipmentList.class, NAUSYS_RestEquipmentList::getEquipment, catalogueSyncService::syncEquipment);

        logger.info("Finished commons sync");
        return nausysSyncService.logCommonsSync();
    }

    public NausysSync sync(NausysSyncType type) {
        return switch (type) {
            case COMMONS -> syncCommons();
            case YACHTS -> syncYachts();
        };
    }

    private <T, D> void sync(String path, Class<T> responseType, Function<T, List<D>> items, Consumer<List<D>> sync) {
        sync.accept(fetch(path, responseType, items));
        logger.info("Finished {} sync", path);
    }

    private <T, D> List<D> fetch(String path, Class<T> responseType, Function<T, List<D>> items, Object... uriVariables) {
        return Optional.ofNullable(nausysClient.post("/" + path, responseType, uriVariables))
                .map(items)
                .orElse(List.of());
    }
}
