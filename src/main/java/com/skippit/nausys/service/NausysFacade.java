package com.skippit.nausys.service;

import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.nausys.CloneSyncService;
import com.skippit.nausys.MigrateSyncService;
import com.skippit.nausys.NausysProperties;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.model.*;
import com.skippit.nausys.util.NausysApi;
import com.skippit.service.admin.NausysSyncService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final NausysProperties properties;
    private String credentials;
    private final RestClient restClient;

    private final CloneSyncService cloneSyncService;
    private final NausysSyncService nausysSyncService;
    private final MigrateSyncService migrateSyncService;
    private final CharterCompanyService charterCompanyService;

    public NausysFacade(
            CloneSyncService cloneSyncService,
            NausysSyncService nausysSyncService,
            MigrateSyncService migrateSyncService,
            CharterCompanyService charterCompanyService,
            RestClient.Builder restClientBuilder,
            NausysProperties properties
    ) {
        this.properties = properties;
        this.restClient = restClientBuilder
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults().withTimeouts(Duration.ofSeconds(10), Duration.ofMinutes(2))))
                .build();
        this.cloneSyncService = cloneSyncService;
        this.nausysSyncService = nausysSyncService;
        this.migrateSyncService = migrateSyncService;
        this.charterCompanyService = charterCompanyService;
    }

    @PostConstruct
    public void init() {
        ObjectNode authJson = JsonNodeFactory.instance.objectNode();
        authJson.put("username", properties.username());
        authJson.put("password", properties.password());
        credentials = authJson.toString();
    }

    private <T> T post(String uri, Class<T> responseType, Object... uriVariables) {
        return restClient.post()
                .uri(uri, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(credentials)
                .retrieve()
                .body(responseType);
    }

    public void syncCharterBases() {
        NAUSYS_RestCharterBaseList restCharterBaseList = post(NausysApi.CHARTER_BASES_URL, NAUSYS_RestCharterBaseList.class);
        cloneSyncService.syncCharterBases(restCharterBaseList);
        logger.info("Finished charterBases sync");
    }

    public void syncSailTypes() {
        NAUSYS_RestSailTypeList restSailTypeList = post(NausysApi.SAIL_TYPES_URL, NAUSYS_RestSailTypeList.class);
        cloneSyncService.syncSailTypes(restSailTypeList);
        logger.info("Finished sailTypes sync");
    }

    public void syncSteeringTypes() {
        NAUSYS_RestSteeringTypeList restSteeringTypeList = post(NausysApi.STEERING_TYPES_URL, NAUSYS_RestSteeringTypeList.class);
        cloneSyncService.syncSteeringTypes(restSteeringTypeList);
        logger.info("Finished steeringTypes sync");
    }

    public void syncCountries() {
        NAUSYS_RestCountryList restCountryList = post(NausysApi.COUNTRIES_URL, NAUSYS_RestCountryList.class);
        cloneSyncService.syncCountries(restCountryList);
        logger.info("Finished countries sync");
    }

    public void syncPriceMeasures() {
        NAUSYS_RestPriceMeasureList restPriceMeasureList = post(NausysApi.PRICE_MEASURES_URL, NAUSYS_RestPriceMeasureList.class);
        cloneSyncService.syncPriceMeasures(restPriceMeasureList);
        logger.info("Finished priceMeasures sync");
    }

    public void syncRegions() {
        NAUSYS_RestRegionList restRegionList = post(NausysApi.REGIONS_URL, NAUSYS_RestRegionList.class);
        cloneSyncService.syncRegions(restRegionList);
        logger.info("Finished regions sync");
    }

    public void syncLocations() {
        NAUSYS_RestLocationList restLocationList = post(NausysApi.LOCATIONS_URL, NAUSYS_RestLocationList.class);
        cloneSyncService.syncLocations(restLocationList);
        logger.info("Finished locations sync");
    }

    public void syncYachtCategories() {
        NAUSYS_RestYachtCategoryList restYachtCategoryList = post(NausysApi.YACHT_CATEGORIES_URL, NAUSYS_RestYachtCategoryList.class);
        cloneSyncService.syncYachtCategories(restYachtCategoryList);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtBuilders() {
        NAUSYS_RestYachtBuilderList restYachtBuilderList = post(NausysApi.YACHT_BUILDERS_URL, NAUSYS_RestYachtBuilderList.class);
        cloneSyncService.syncYachtBuilders(restYachtBuilderList);
        logger.info("Finished yachtBuilders sync");
    }

    public void syncYachtModels() {
        NAUSYS_RestYachtModelList restYachtModelList = post(NausysApi.YACHT_MODELS_URL, NAUSYS_RestYachtModelList.class);
        cloneSyncService.syncYachtModels(restYachtModelList);
        logger.info("Finished yachtModels sync");
    }

    public void syncServices() {
        NAUSYS_RestServiceList restServiceList = post(NausysApi.SERVICES_URL, NAUSYS_RestServiceList.class);
        cloneSyncService.syncServices(restServiceList);
        logger.info("Finished services sync");
    }

    public void syncEquipmentCategories() {
        NAUSYS_RestEquipmentCategoryList restEquipmentCategoryList = post(NausysApi.EQUIPMENT_CATEGORIES_URL, NAUSYS_RestEquipmentCategoryList.class);
        cloneSyncService.syncEquipmentCategories(restEquipmentCategoryList);
        logger.info("Finished equipmentCategories sync");
    }

    public void syncEquipment() {
        NAUSYS_RestEquipmentList restEquipmentList = post(NausysApi.EQUIPMENT_URL, NAUSYS_RestEquipmentList.class);
        cloneSyncService.syncEquipment(restEquipmentList);
        logger.info("Finished equipment sync");
    }

    public void syncCharterCompanies() {
        NAUSYS_RestCharterCompanyList restCharterCompanyList = post(NausysApi.CHARTER_COMPANIES_URL, NAUSYS_RestCharterCompanyList.class);
        cloneSyncService.syncCharterCompanies(restCharterCompanyList);
        logger.info("Finished charterCompanies sync");
    }

    public void syncSeasons() {
        NAUSYS_RestSeasonList restSeasonList = post(NausysApi.SEASONS_URL, NAUSYS_RestSeasonList.class);
        cloneSyncService.syncSeasons(restSeasonList);
        logger.info("Finished seasons sync");
    }

    public NausysSync syncYachts() {
        charterCompanyService.findAll()
                .stream()
                .map(CharterCompany::getId)
                .forEach(companyId -> {
                    NAUSYS_RestYachtList restYachtList = post(NausysApi.YACHTS_URL, NAUSYS_RestYachtList.class, companyId);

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
