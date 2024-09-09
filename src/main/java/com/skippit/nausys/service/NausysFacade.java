package com.skippit.nausys.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.model.admin.NausysSync;
import com.skippit.model.product.yacht.*;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.util.NausysApi;
import com.skippit.nausys.util.transform.*;
import com.skippit.service.admin.NausysSyncService;
import com.skippit.service.product.yacht.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final ObjectNode authJson;
    private final HttpHeaders headers;
    private final RestTemplate restTemplate = new RestTemplate();

    private final YachtService yachtService;
    private final SeasonService seasonService;
    private final LocationService locationService;
    private final EquipmentService equipmentService;
    private final NausysSyncService nausysSyncService;
    private final YachtModelService yachtModelService;
    private final CharterBaseService charterBaseService;
    private final PriceMeasureService priceMeasureService;
    private final ExtraServiceService extraServiceService;
    private final CharterCompanyService charterCompanyService;
    private final YachtTechnicalService yachtTechnicalService;

    /**
     * Constructor
     */
    public NausysFacade(
            YachtService yachtService,
            SeasonService seasonService,
            LocationService locationService,
            EquipmentService equipmentService,
            NausysSyncService nausysSyncService,
            YachtModelService yachtModelService,
            CharterBaseService charterBaseService,
            PriceMeasureService priceMeasureService,
            ExtraServiceService extraServiceService,
            CharterCompanyService charterCompanyService,
            YachtTechnicalService yachtTechnicalService
    ) {
        this.yachtService = yachtService;
        this.seasonService = seasonService;
        this.locationService = locationService;
        this.equipmentService = equipmentService;
        this.nausysSyncService = nausysSyncService;
        this.yachtModelService = yachtModelService;
        this.charterBaseService = charterBaseService;
        this.priceMeasureService = priceMeasureService;
        this.extraServiceService = extraServiceService;
        this.charterCompanyService = charterCompanyService;
        this.yachtTechnicalService = yachtTechnicalService;

        ObjectMapper mapper = new ObjectMapper();
        authJson = mapper.createObjectNode();
        authJson.put("username", "rest281@TTTTT");
        authJson.put("password", "8u1U4g8z");

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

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

    public void syncPriceMeasures() {
        List<PriceMeasure> priceMeasures = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.PRICE_MEASURES_URL, request, NAUSYS_RestPriceMeasureList.class)

        )
                .map(NAUSYS_RestPriceMeasureList::getPriceMeasures)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformPriceMeasure::fromNausys)
                .toList();

        priceMeasureService.save(priceMeasures);
        logger.info("Finished priceMeasures sync");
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

    public void syncServices() {
        List<ExtraService> services = Optional.ofNullable(restTemplate.postForObject(NausysApi.SERVICES_URL, request, NAUSYS_RestServiceList.class))
                .map(NAUSYS_RestServiceList::getServices)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformService::fromNausys)
                .toList();

        extraServiceService.save(services);
        logger.info("Finished services sync");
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
                .map(eq -> {
                    if (eq.getId().equals(1411503L)) {
                        logger.info("Found the equipment: 1411503");
                    }
                    return eq;
                })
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

    public void syncSeasons() {
        List<NAUSYS_RestSeason> seasonList = Optional.ofNullable(restTemplate
                .postForObject(NausysApi.SEASONS_URL, request, NAUSYS_RestSeasonList.class)
        )
                .map(NAUSYS_RestSeasonList::getSeasons)
                .stream()
                .flatMap(Collection::stream)
                .toList();

        List<Season> seasons = seasonList
                .stream()
                .map(TransformSeason::fromNausys)
                .toList();

        List<SeasonLocationAssoc> locationAssocs = seasonList
                .stream()
                .flatMap(season ->
                        season.getLocationsId().stream()
                                .map(locationId -> TransformSeason.fromNausys(season.getId(), locationId))
                )
                .toList();

        seasonService.saveSeasons(seasons);
        seasonService.saveLocations(locationAssocs);
        logger.info("Finished seasons sync");
    }

    public void syncYachts() {
        charterCompanyService.findAll()
                .stream()
                .map(CharterCompany::getId)
                .forEach(companyId -> {
                    Map<String, Object> params = new HashMap<>();
                    params.put("charterCompanyId", companyId);

                    List<NAUSYS_RestYacht> restYachts = Optional.ofNullable(restTemplate
                                    .postForObject(NausysApi.YACHTS_URL, request, NAUSYS_RestYachtList.class, params)
                            )
                            .map(NAUSYS_RestYachtList::getYachts)
                            .stream()
                            .flatMap(Collection::stream)
                            .toList();

                    List<Yacht> yachts = restYachts
                            .stream()
                            .map(TransformYacht::fromNausys)
                            .toList();

                    List<YachtEquipmentAssoc> equipmentAssocs = restYachts
                            .stream()
                            .flatMap(yacht ->
                                    yacht.getStandardYachtEquipment().stream()
                                            .filter(equipment -> !equipment.getEquipmentId().equals(1411503L))
                                            .map(equipment -> TransformEquipment.fromNausys(yacht.getId(), equipment))
                            )
                            .toList();

                    List<YachtSeason> seasons = restYachts
                            .stream()
                            .flatMap(yacht -> yacht.getSeasonSpecificData()
                                    .stream()
                                    .map(season -> TransformYacht.fromNausys(yacht.getId(), season))
                            )
                            .toList();

                    List<YachtPrice> prices = restYachts.stream()
                            .flatMap(yacht -> yacht.getSeasonSpecificData()
                                    .stream()
                                    .flatMap(season -> {
                                        YachtSeason.ID id = new YachtSeason.ID(
                                                yacht.getId(),
                                                season.getSeasonId(),
                                                season.getBaseId(),
                                                season.getLocationId()
                                        );
                                        return season.getPrices()
                                                .stream()
                                                .map(price -> TransformYacht.fromNausys(id, price));
                                    })
                            )
                            .toList();

                    List<YachtServicePrice> services = restYachts.stream()
                            .flatMap(yacht -> yacht.getSeasonSpecificData()
                                    .stream()
                                    .flatMap(season -> {
                                        YachtSeason.ID id = new YachtSeason.ID(
                                                yacht.getId(),
                                                season.getSeasonId(),
                                                season.getBaseId(),
                                                season.getLocationId()
                                        );
                                        return season.getServices()
                                                .stream()
                                                .map(service -> TransformYacht.fromNausys(id, service));
                                    })
                            )
                            .toList();

                    List<YachtAdditionalEquipmentPrice> additionalYachtEquipment = restYachts.stream()
                            .flatMap(yacht -> yacht.getSeasonSpecificData()
                                    .stream()
                                    .flatMap(season -> {
                                        YachtSeason.ID id = new YachtSeason.ID(
                                                yacht.getId(),
                                                season.getSeasonId(),
                                                season.getBaseId(),
                                                season.getLocationId()
                                        );
                                        return season.getAdditionalYachtEquipment()
                                                .stream()
                                                .map(additionalEquipment -> TransformYacht.fromNausys(id, additionalEquipment));
                                    })
                            )
                            .toList();

                    yachtService.saveYachts(yachts);
                    yachtService.saveEquipment(equipmentAssocs);
                    yachtService.saveSeasons(seasons);
                    yachtService.savePrices(prices);
                    yachtService.saveServices(services);
                    yachtService.saveAdditionalEquipment(additionalYachtEquipment);
                });

        logger.info("Finished yachts sync");
    }

    public NausysSync sync() {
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
        syncYachts();

        return nausysSyncService.logSync();
    }
}
