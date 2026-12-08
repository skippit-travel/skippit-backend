package com.skippit.nausys.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.model.admin.NausysSync;
import com.skippit.model.admin.NausysSyncType;
import com.skippit.nausys.CloneSyncService;
import com.skippit.nausys.MigrateSyncService;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.model.*;
import com.skippit.nausys.util.NausysApi;
import com.skippit.service.admin.NausysSyncService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

import java.time.Duration;
import java.util.*;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    @Value("${nausys.username}")
    private String username;

    @Value("${nausys.password}")
    private String password;

    private HttpEntity<String> request;
    private final RestTemplate restTemplate;

    private final CloneSyncService cloneSyncService;
    private final NausysSyncService nausysSyncService;
    private final MigrateSyncService migrateSyncService;
    private final CharterCompanyService charterCompanyService;


    /**
     * Constructor
     *
     * @param cloneSyncService CloneSyncService
     * @param nausysSyncService NausysSyncService
     * @param migrateSyncService TransformSyncService
     * @param charterCompanyService CharterCompanyService
     */
    public NausysFacade(
            CloneSyncService cloneSyncService,
            NausysSyncService nausysSyncService,
            MigrateSyncService migrateSyncService,
            CharterCompanyService charterCompanyService,
            RestTemplateBuilder restTemplateBuilder
    ) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofMinutes(2))
                .build();
        this.cloneSyncService = cloneSyncService;
        this.nausysSyncService = nausysSyncService;
        this.migrateSyncService = migrateSyncService;
        this.charterCompanyService = charterCompanyService;
    }

    @PostConstruct
    public void init() {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode authJson = mapper.createObjectNode();
        authJson.put("username", username);
        authJson.put("password", password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        request = new HttpEntity<>(authJson.toString(), headers);
    }

    public void syncCharterBases() {
        NAUSYS_RestCharterBaseList restCharterBaseList = restTemplate.postForObject(NausysApi.CHARTER_BASES_URL, request, NAUSYS_RestCharterBaseList.class);
        cloneSyncService.syncCharterBases(restCharterBaseList);
        logger.info("Finished charterBases sync");
    }

    public void syncSailTypes() {
        NAUSYS_RestSailTypeList restSailTypeList = restTemplate.postForObject(NausysApi.SAIL_TYPES_URL, request, NAUSYS_RestSailTypeList.class);
        cloneSyncService.syncSailTypes(restSailTypeList);
        logger.info("Finished sailTypes sync");
    }

    public void syncSteeringTypes() {
        NAUSYS_RestSteeringTypeList restSteeringTypeList = restTemplate.postForObject(NausysApi.STEERING_TYPES_URL, request, NAUSYS_RestSteeringTypeList.class);
        cloneSyncService.syncSteeringTypes(restSteeringTypeList);
        logger.info("Finished steeringTypes sync");
    }

    public void syncCountries() {
        NAUSYS_RestCountryList restCountryList = restTemplate.postForObject(NausysApi.COUNTRIES_URL, request, NAUSYS_RestCountryList.class);
        cloneSyncService.syncCountries(restCountryList);
        logger.info("Finished countries sync");
    }

    public void syncCountryStates() {
        NAUSYS_RestCountryStateList restCountryStateList = restTemplate.postForObject(NausysApi.COUNTRY_STATES_URL, request, NAUSYS_RestCountryStateList.class);
        cloneSyncService.syncCountryStates(restCountryStateList);
        logger.info("Finished countrystates sync");
    }

    public void syncPriceMeasures() {
        NAUSYS_RestPriceMeasureList restPriceMeasureList = restTemplate.postForObject(NausysApi.PRICE_MEASURES_URL, request, NAUSYS_RestPriceMeasureList.class);
        cloneSyncService.syncPriceMeasures(restPriceMeasureList);
        logger.info("Finished priceMeasures sync");
    }

    public void syncRegions() {
        NAUSYS_RestRegionList restRegionList = restTemplate.postForObject(NausysApi.REGIONS_URL, request, NAUSYS_RestRegionList.class);
        cloneSyncService.syncRegions(restRegionList);
        logger.info("Finished regions sync");
    }

    public void syncLocations() {
        NAUSYS_RestLocationList restLocationList = restTemplate.postForObject(NausysApi.LOCATIONS_URL, request, NAUSYS_RestLocationList.class);
        cloneSyncService.syncLocations(restLocationList);
        logger.info("Finished locations sync");
    }

    public void syncYachtCategories() {
        NAUSYS_RestYachtCategoryList restYachtCategoryList = restTemplate.postForObject(NausysApi.YACHT_CATEGORIES_URL, request, NAUSYS_RestYachtCategoryList.class);
        cloneSyncService.syncYachtCategories(restYachtCategoryList);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtBuilders() {
        NAUSYS_RestYachtBuilderList restYachtBuilderList = restTemplate.postForObject(NausysApi.YACHT_BUILDERS_URL, request, NAUSYS_RestYachtBuilderList.class);
        cloneSyncService.syncYachtBuilders(restYachtBuilderList);
        logger.info("Finished yachtBuilders sync");
    }


    public void syncYachtModels() {
        NAUSYS_RestYachtModelList restYachtModelList = restTemplate.postForObject(NausysApi.YACHT_MODELS_URL, request, NAUSYS_RestYachtModelList.class);
        cloneSyncService.syncYachtModels(restYachtModelList);
        logger.info("Finished yachtModels sync");
    }

    public void syncServices() {
        NAUSYS_RestServiceList restServiceList = restTemplate.postForObject(NausysApi.SERVICES_URL, request, NAUSYS_RestServiceList.class);
        cloneSyncService.syncServices(restServiceList);
        logger.info("Finished services sync");
    }

    public void syncEquipmentCategories() {
        NAUSYS_RestEquipmentCategoryList restEquipmentCategoryList = restTemplate.postForObject(NausysApi.EQUIPMENT_CATEGORIES_URL, request, NAUSYS_RestEquipmentCategoryList.class);
        cloneSyncService.syncEquipmentCategories(restEquipmentCategoryList);
        logger.info("Finished equipmentCategories sync");
    }

    public void syncEquipment() {
        NAUSYS_RestEquipmentList restEquipmentList = restTemplate.postForObject(NausysApi.EQUIPMENT_URL, request, NAUSYS_RestEquipmentList.class);
        cloneSyncService.syncEquipment(restEquipmentList);
        logger.info("Finished equipment sync");
    }

    public void syncCharterCompanies() {
        NAUSYS_RestCharterCompanyList restCharterCompanyList = restTemplate.postForObject(NausysApi.CHARTER_COMPANIES_URL, request, NAUSYS_RestCharterCompanyList.class);
        cloneSyncService.syncCharterCompanies(restCharterCompanyList);
        logger.info("Finished charterCompanies sync");
    }

    public void syncSeasons() {
        NAUSYS_RestSeasonList restSeasonList = restTemplate.postForObject(NausysApi.SEASONS_URL, request, NAUSYS_RestSeasonList.class);
        cloneSyncService.syncSeasons(restSeasonList);
        logger.info("Finished seasons sync");
    }

    public NausysSync syncYachts() {
        charterCompanyService.findAll()
                .stream()
                .map(CharterCompany::getId)
                .forEach(companyId -> {
                    Map<String, Object> params = new HashMap<>();
                    params.put("charterCompanyId", companyId);

                    NAUSYS_RestYachtList restYachtList = restTemplate.postForObject(NausysApi.YACHTS_URL, request, NAUSYS_RestYachtList.class, params);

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
        syncCountryStates();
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
