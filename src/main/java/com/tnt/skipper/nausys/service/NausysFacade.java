package com.tnt.skipper.nausys.service;

import com.tnt.skipper.nausys.dto.*;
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
import java.util.Map;

@Service
public class NausysFacade {
    private final Logger logger = LoggerFactory.getLogger(NausysFacade.class);

    private final HttpEntity<String> request;
    private final JSONObject authJson = new JSONObject();
    private final HttpHeaders headers = new HttpHeaders();
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String CHARTER_BASES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/charterBases";
    private static final String CHARTER_COMPANIES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/charterCompanies";
    private static final String COUNTRIES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/countries";
    private static final String COUNTRY_STATES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/countrystates";
    private static final String LOCATIONS_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/locations";
    private static final String REGIONS_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/regions";
    private static final String YACHT_BUILDERS_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtBuilders";
    private static final String YACHT_CATEGORIES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtCategories";
    private static final String YACHT_MODELS_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtModels";
    private static final String EQUIPMENT_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/equipment";
    private static final String EQUIPMENT_CATEGORIES_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/equipmentCategories";
    private static final String YACHTS_URL = "http://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachts/{charterCompanyId}";

    /**
     * Constructor
     */
    public NausysFacade() {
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
                .postForObject(CHARTER_BASES_URL, request, NAUSYS_RestCharterBaseList.class);
        logger.info("Finished charterBases sync");
    }

    public void syncCharterCompanies() {
        NAUSYS_RestCharterCompanyList companies = restTemplate
                .postForObject(CHARTER_COMPANIES_URL, request, NAUSYS_RestCharterCompanyList.class);
        logger.info("Finished charterCompanies sync");
    }

    public void syncCountries() {
        NAUSYS_RestCountryList countries = restTemplate
                .postForObject(COUNTRIES_URL, request, NAUSYS_RestCountryList.class);
        logger.info("Finished countries sync");
    }

    public void syncCountryStates() {
        NAUSYS_RestCountryStateList states = restTemplate
                .postForObject(COUNTRY_STATES_URL, request, NAUSYS_RestCountryStateList.class);
        logger.info("Finished countrystates sync");
    }

    public void syncLocations() {
        NAUSYS_RestLocationList locations = restTemplate
                .postForObject(LOCATIONS_URL, request, NAUSYS_RestLocationList.class);
        logger.info("Finished locations sync");
    }

    public void syncRegions() {
        NAUSYS_RestRegionList regions = restTemplate
                .postForObject(REGIONS_URL, request, NAUSYS_RestRegionList.class);
        logger.info("Finished regions sync");
    }

    public void syncYachtBuilders() {
        NAUSYS_RestYachtBuilderList builders = restTemplate
                .postForObject(YACHT_BUILDERS_URL, request, NAUSYS_RestYachtBuilderList.class);
        logger.info("Finished yachtBuilders sync");
    }

    public void syncYachtCategories() {
        NAUSYS_RestYachtCategoryList categories = restTemplate
                .postForObject(YACHT_CATEGORIES_URL, request, NAUSYS_RestYachtCategoryList.class);
        logger.info("Finished yachtCategories sync");
    }

    public void syncYachtModels() {
        NAUSYS_RestYachtModelList models = restTemplate
                .postForObject(YACHT_MODELS_URL, request, NAUSYS_RestYachtModelList.class);
        logger.info("Finished yachtModels sync");
    }

    public void syncEquipment() {
        NAUSYS_RestEquipmentList equipment = restTemplate
                .postForObject(EQUIPMENT_URL, request, NAUSYS_RestEquipmentList.class);
        logger.info("Finished equipment sync");
    }

    public void syncEquipmentCategories() {
        NAUSYS_RestEquipmentCategoryList equipmentCategories = restTemplate
                .postForObject(EQUIPMENT_CATEGORIES_URL, request, NAUSYS_RestEquipmentCategoryList.class);
        logger.info("Finished yachtModels sync");
    }

    public void syncYachts() {
        Map<String, Object> params = new HashMap<>();
        params.put("charterCompanyId", 102701);

        NAUSYS_RestYachtList nausysYachts = restTemplate
                .postForObject(YACHTS_URL, request, NAUSYS_RestYachtList.class, params);
        logger.info("Finished yachts sync");
    }
}
