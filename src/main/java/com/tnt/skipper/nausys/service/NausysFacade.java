package com.tnt.skipper.nausys.service;

import com.tnt.skipper.model.admin.NausysSync;
import com.tnt.skipper.model.product.*;
import com.tnt.skipper.nausys.dto.*;
import com.tnt.skipper.nausys.util.NausysApi;
import com.tnt.skipper.nausys.util.transform.*;
import com.tnt.skipper.service.admin.NausysSyncService;
import com.tnt.skipper.service.product.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.configurationprocessor.json.JSONException;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final HttpEntity<String> request;
    private final JSONObject authJson = new JSONObject();
    private final HttpHeaders headers = new HttpHeaders();
    private final RestTemplate restTemplate = new RestTemplate();

    private final YachtService yachtService;
    private final LocationService locationService;
    private final EquipmentService equipmentService;
    private final NausysSyncService nausysSyncService;
    private final YachtModelService yachtModelService;
    private final CharterBaseService charterBaseService;
    private final CharterCompanyService charterCompanyService;
    private final YachtTechnicalService yachtTechnicalService;

    /**
     * Constructor
     */
    public NausysFacade(
            YachtService yachtService,
            LocationService locationService,
            EquipmentService equipmentService,
            NausysSyncService nausysSyncService,
            YachtModelService yachtModelService,
            CharterBaseService charterBaseService,
            CharterCompanyService charterCompanyService,
            YachtTechnicalService yachtTechnicalService
    ) {
        this.yachtService = yachtService;
        this.locationService = locationService;
        this.equipmentService = equipmentService;
        this.nausysSyncService = nausysSyncService;
        this.yachtModelService = yachtModelService;
        this.charterBaseService = charterBaseService;
        this.charterCompanyService = charterCompanyService;
        this.yachtTechnicalService = yachtTechnicalService;

        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            authJson.put("username", "rest281@TTTTT");
            authJson.put("password", "8u1U4g8z");
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        request = new HttpEntity<>(authJson.toString(), headers);
    }

    public void syncCharterBases() {
        List<CharterBase> bases = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.CHARTER_BASES_URL, request, NAUSYS_RestCharterBaseList.class)
        )
                .map(NAUSYS_RestCharterBaseList::getBases)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterBase::fromNausys)
                .toList();

        charterBaseService.save(bases);
        logger.info("Finished charterBases sync");
    }

    public void syncSailTypes() {
        List<SailType> sailTypes = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.SAIL_TYPES_URL, request, NAUSYS_RestSailTypeList.class)
        )
                .map(NAUSYS_RestSailTypeList::getSailTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformYachtTechnical::fromNausys)
                .toList();

        yachtTechnicalService.saveSailTypes(sailTypes);
        logger.info("Finished sailTypes sync");
    }

    public void syncSteeringTypes() {
        List<SteeringType> steeringTypes = Optional.ofNullable(restTemplate
                        .postForObject(NausysApi.STEERING_TYPES_URL, request, NAUSYS_RestSteeringTypeList.class)
                )
                .map(NAUSYS_RestSteeringTypeList::getSteeringTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformYachtTechnical::fromNausys)
                .toList();

        yachtTechnicalService.saveSteeringTypes(steeringTypes);
        logger.info("Finished steeringTypes sync");
    }

    public void syncCountries() {
        List<Country> countries = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.COUNTRIES_URL, request, NAUSYS_RestCountryList.class)
        )
                .map(NAUSYS_RestCountryList::getCountries)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformLocation::fromNausys)
                .toList();

        locationService.saveCountries(countries);
        logger.info("Finished countries sync");
    }

    public void syncCountryStates() {
        NAUSYS_RestCountryStateList states = restTemplate
                .postForObject(NausysApi.COUNTRY_STATES_URL, request, NAUSYS_RestCountryStateList.class);
        logger.info("Finished countrystates sync");
    }

    public void syncRegions() {
        List<Region> regions = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.REGIONS_URL, request, NAUSYS_RestRegionList.class)
        )
                .map(NAUSYS_RestRegionList::getRegions)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformLocation::fromNausys)
                .toList();

        locationService.saveRegions(regions);
        logger.info("Finished regions sync");
    }

    public void syncLocations() {
        List<Location> locations = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.LOCATIONS_URL, request, NAUSYS_RestLocationList.class)
        )
                .map(NAUSYS_RestLocationList::getLocations)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformLocation::fromNausys)
                .toList();

        locationService.saveLocations(locations);
        logger.info("Finished locations sync");
    }

    public void syncYachtCategories() {
        List<YachtCategory> categories = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.YACHT_CATEGORIES_URL, request, NAUSYS_RestYachtCategoryList.class)
        )
                .map(NAUSYS_RestYachtCategoryList::getCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformYachtModel::fromNausys)
                .toList();

        yachtModelService.saveCategories(categories);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtBuilders() {
        List<YachtBuilder> builders = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.YACHT_BUILDERS_URL, request, NAUSYS_RestYachtBuilderList.class)
        )
                .map(NAUSYS_RestYachtBuilderList::getBuilders)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformYachtModel::fromNausys)
                .toList();

        yachtModelService.saveBuilders(builders);
        logger.info("Finished yachtBuilders sync");
    }


    public void syncYachtModels() {
        List<YachtModel> models = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.YACHT_MODELS_URL, request, NAUSYS_RestYachtModelList.class)
        )
                .map(NAUSYS_RestYachtModelList::getModels)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformYachtModel::fromNausys)
                .toList();

        yachtModelService.saveModels(models);
        logger.info("Finished yachtModels sync");
    }

    public void syncEquipmentCategories() {
        List<EquipmentCategory> equipmentCategories = Optional.ofNullable(
                    restTemplate.postForObject(NausysApi.EQUIPMENT_CATEGORIES_URL, request, NAUSYS_RestEquipmentCategoryList.class)
                )
                .map(NAUSYS_RestEquipmentCategoryList::getEquipmentCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformEquipment::fromNausys)
                .toList();

        equipmentService.saveCategories(equipmentCategories);
        logger.info("Finished equipmentCategories sync");
    }

    public void syncEquipment() {
        List<Equipment> equipment = Optional.ofNullable(restTemplate.postForObject(NausysApi.EQUIPMENT_URL, request, NAUSYS_RestEquipmentList.class))
                .map(NAUSYS_RestEquipmentList::getEquipment)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformEquipment::fromNausys)
                .toList();

        equipmentService.saveEquipment(equipment);
        logger.info("Finished equipment sync");
    }

    public void syncCharterCompanies() {
        List<CharterCompany> companies = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.CHARTER_COMPANIES_URL, request, NAUSYS_RestCharterCompanyList.class)
        )
                .map(NAUSYS_RestCharterCompanyList::getCompanies)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterCompany::fromNausys)
                .toList();

        charterCompanyService.save(companies);
        logger.info("Finished charterCompanies sync");
    }

    public void syncYachts() {
        charterCompanyService.findAll()
                .stream()
                .map(CharterCompany::getId)
                .forEach(companyId -> {
                    Map<String, Object> params = new HashMap<>();
                    params.put("charterCompanyId", companyId);

                    List<NAUSYS_RestYacht> yachtList = Optional.ofNullable(restTemplate
                                    .postForObject(NausysApi.YACHTS_URL, request, NAUSYS_RestYachtList.class, params)
                            )
                            .map(NAUSYS_RestYachtList::getYachts)
                            .stream()
                            .flatMap(Collection::stream)
                            .toList();

                    List<Yacht> yachts = yachtList
                            .stream()
                            .map(TransformYacht::fromNausys)
                            .toList();

                    List<YachtEquipmentAssoc> equipmentAssocs = yachtList
                            .stream()
                            .flatMap(yacht ->
                                    yacht.getStandardYachtEquipment().stream()
                                            .map(equipment -> TransformEquipment.fromNausys(yacht.getId(), equipment))
                            )
                            .toList();

                    yachtService.saveYachts(yachts);
                    yachtService.saveEquipment(equipmentAssocs);
                });

        logger.info("Finished yachts sync");
    }

    public NausysSync sync() {
        syncCountries();
        syncRegions();
        syncLocations();

        syncCharterCompanies();
        syncCharterBases();
        syncCountryStates();

        syncSailTypes();
        syncSteeringTypes();

        syncYachtCategories();
        syncYachtBuilders();
        syncYachtModels();

        syncEquipmentCategories();
        syncEquipment();

        syncCharterCompanies();
        syncYachts();

        return nausysSyncService.logSync();
    }
}
