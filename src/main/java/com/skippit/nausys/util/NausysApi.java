package com.skippit.nausys.util;

public class NausysApi {
    /**
     * Private constructor to hide the public implicit one
     */
    private NausysApi() {}

    public static final String CHARTER_BASES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/charterBases";
    public static final String CHARTER_COMPANIES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/charterCompanies";
    public static final String SAIL_TYPES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/sailTypes";
    public static final String STEERING_TYPES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/steeringTypes";
    public static final String COUNTRIES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/countries";
    public static final String COUNTRY_STATES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/countrystates";
    public static final String PRICE_MEASURES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/priceMeasures";
    public static final String LOCATIONS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/locations";
    public static final String REGIONS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/regions";
    public static final String SEASONS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/seasons";
    public static final String YACHT_BUILDERS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtBuilders";
    public static final String YACHT_CATEGORIES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtCategories";
    public static final String YACHT_MODELS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachtModels";
    public static final String SERVICES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/services";
    public static final String EQUIPMENT_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/equipment";
    public static final String EQUIPMENT_CATEGORIES_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/equipmentCategories";
    public static final String YACHTS_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6/yachts/{charterCompanyId}";
}
