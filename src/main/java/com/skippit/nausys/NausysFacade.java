package com.skippit.nausys;

import com.skippit.nausys.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysClient nausysClient;
    private final YachtSyncService yachtSyncService;
    private final NausysSyncService nausysSyncService;
    private final CatalogueSyncService catalogueSyncService;
    private final NssCharterCompanyService nssCharterCompanyService;

    public NausysFacade(
            NausysClient nausysClient,
            YachtSyncService yachtSyncService,
            NausysSyncService nausysSyncService,
            CatalogueSyncService catalogueSyncService,
            NssCharterCompanyService nssCharterCompanyService
    ) {
        this.nausysClient = nausysClient;
        this.yachtSyncService = yachtSyncService;
        this.nausysSyncService = nausysSyncService;
        this.catalogueSyncService = catalogueSyncService;
        this.nssCharterCompanyService = nssCharterCompanyService;
    }

    public synchronized NausysSync syncYachts() {
        List<NAUSYS_RestCharterCompany> companies = fetch("charterCompanies", NAUSYS_RestCharterCompanyList.class, NAUSYS_RestCharterCompanyList::getCompanies);
        nssCharterCompanyService.saveCompanies(companies);
        for (NAUSYS_RestCharterCompany company : companies) {
            NAUSYS_RestYachtList yachtList = nausysClient.post("/yachts/{charterCompanyId}", NAUSYS_RestYachtList.class, company.getId());
            List<NAUSYS_RestYacht> yachts = yachtList == null || !"OK".equals(yachtList.getStatus()) ? null : yachtList.getYachts();
            if (yachts == null || yachts.isEmpty()) {
                logger.warn("Skipped charter company {}: Nausys returned no yachts for it", company.getId());
                continue;
            }
            yachtSyncService.syncYachts(company.getId(), yachts);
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

    private <T extends NAUSYS_RestList, D> void sync(String path, Class<T> responseType, Function<T, List<D>> items, Consumer<List<D>> sync) {
        sync.accept(fetch(path, responseType, items));
        logger.info("Finished {} sync", path);
    }

    private <T extends NAUSYS_RestList, D> List<D> fetch(String path, Class<T> responseType, Function<T, List<D>> items) {
        T response = nausysClient.post("/" + path, responseType);
        if (response == null || response.getStatus() != null && !"OK".equals(response.getStatus())) {
            String status = response == null ? "no answer" : response.getStatus();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Nausys answered " + path + " with " + status);
        }
        return Optional.ofNullable(items.apply(response)).orElse(List.of());
    }
}
