package com.tnt.skipper.nausys.service;

import com.tnt.skipper.model.product.*;
import com.tnt.skipper.nausys.dto.*;
import com.tnt.skipper.nausys.util.NausysApi;
import com.tnt.skipper.nausys.util.transform.TransformCharterCompany;
import com.tnt.skipper.nausys.util.transform.TransformEquipment;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
import com.tnt.skipper.nausys.util.transform.TransformYachtModel;
import com.tnt.skipper.service.product.CharterCompanyService;
import com.tnt.skipper.service.product.EquipmentService;
import com.tnt.skipper.service.product.YachtModelService;
import com.tnt.skipper.service.product.YachtService;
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
    private final EquipmentService equipmentService;
    private final YachtModelService yachtModelService;
    private final CharterCompanyService charterCompanyService;

    /**
     * Constructor
     */
    public NausysFacade(
            YachtService yachtService,
            EquipmentService equipmentService,
            YachtModelService yachtModelService,
            CharterCompanyService charterCompanyService
    ) {
        this.yachtService = yachtService;
        this.equipmentService = equipmentService;
        this.yachtModelService = yachtModelService;
        this.charterCompanyService = charterCompanyService;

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
        NAUSYS_RestCharterBaseList bases = restTemplate
                .postForObject(NausysApi.CHARTER_BASES_URL, request, NAUSYS_RestCharterBaseList.class);
        logger.info("Finished charterBases sync");
    }

    public void syncCountries() {
        NAUSYS_RestCountryList countries = restTemplate
                .postForObject(NausysApi.COUNTRIES_URL, request, NAUSYS_RestCountryList.class);
        logger.info("Finished countries sync");
    }

    public void syncCountryStates() {
        NAUSYS_RestCountryStateList states = restTemplate
                .postForObject(NausysApi.COUNTRY_STATES_URL, request, NAUSYS_RestCountryStateList.class);
        logger.info("Finished countrystates sync");
    }

    public void syncLocations() {
        NAUSYS_RestLocationList locations = restTemplate
                .postForObject(NausysApi.LOCATIONS_URL, request, NAUSYS_RestLocationList.class);
        logger.info("Finished locations sync");
    }

    public void syncRegions() {
        NAUSYS_RestRegionList regions = restTemplate
                .postForObject(NausysApi.REGIONS_URL, request, NAUSYS_RestRegionList.class);
        logger.info("Finished regions sync");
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
}
