package com.tnt.skipper.nausys.service;

import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.nausys.dto.*;
import com.tnt.skipper.nausys.util.NausysApi;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final HttpEntity<String> request;
    private final JSONObject authJson = new JSONObject();
    private final HttpHeaders headers = new HttpHeaders();
    private final RestTemplate restTemplate = new RestTemplate();

    private final YachtService yachtService;

    /**
     * Constructor
     */
    public NausysFacade(
            YachtService yachtService
    ) {
        this.yachtService = yachtService;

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

    public void syncCharterCompanies() {
        NAUSYS_RestCharterCompanyList companies = restTemplate
                .postForObject(NausysApi.CHARTER_COMPANIES_URL, request, NAUSYS_RestCharterCompanyList.class);
        logger.info("Finished charterCompanies sync");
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

    public void syncYachtBuilders() {
        NAUSYS_RestYachtBuilderList builders = restTemplate
                .postForObject(NausysApi.YACHT_BUILDERS_URL, request, NAUSYS_RestYachtBuilderList.class);
        logger.info("Finished yachtBuilders sync");
    }

    public void syncYachtCategories() {
        NAUSYS_RestYachtCategoryList categories = restTemplate
                .postForObject(NausysApi.YACHT_CATEGORIES_URL, request, NAUSYS_RestYachtCategoryList.class);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtModels() {
        NAUSYS_RestYachtModelList models = restTemplate
                .postForObject(NausysApi.YACHT_MODELS_URL, request, NAUSYS_RestYachtModelList.class);
        logger.info("Finished yachtModels sync");
    }

    public void syncEquipment() {
        NAUSYS_RestEquipmentList equipment = restTemplate
                .postForObject(NausysApi.EQUIPMENT_URL, request, NAUSYS_RestEquipmentList.class);
        logger.info("Finished equipment sync");
    }

    public void syncEquipmentCategories() {
        NAUSYS_RestEquipmentCategoryList equipmentCategories = restTemplate
                .postForObject(NausysApi.EQUIPMENT_CATEGORIES_URL, request, NAUSYS_RestEquipmentCategoryList.class);
        logger.info("Finished yachtModels sync");
    }

    public void syncYachts() {
        Map<String, Object> params = new HashMap<>();
        params.put("charterCompanyId", 102701);

        List<Yacht> yachts = restTemplate
                .postForObject(NausysApi.YACHTS_URL, request, NAUSYS_RestYachtList.class, params)
                .getYachts().stream()
                .map(TransformYacht::fromNausys)
                .toList();

        yachtService.save(yachts);
        logger.info("Finished yachts sync");
    }
}
