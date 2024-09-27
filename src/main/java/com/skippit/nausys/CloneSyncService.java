package com.skippit.nausys;

import com.skippit.nausys.dto.*;
import com.skippit.nausys.model.*;
import com.skippit.nausys.service.*;
import com.skippit.nausys.util.transform.*;
import com.skippit.nausys.util.transform.clone.*;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class CloneSyncService {

    private final NssYachtService nssYachtService;
    private final SeasonService seasonService;
    private final NssLocationService nssLocationService;
    private final NssEquipmentService nssEquipmentService;
    private final NssYachtModelService nssYachtModelService;
    private final CharterBaseService charterBaseService;
    private final PriceMeasureService priceMeasureService;
    private final ExtraServiceService extraServiceService;
    private final CharterCompanyService charterCompanyService;
    private final NssYachtTechnicalService nssYachtTechnicalService;

    /**
     * Constructor
     *
     * @param nssYachtService YachtService
     * @param seasonService SeasonService
     * @param nssLocationService LocationService
     * @param nssEquipmentService EquipmentService
     * @param nssYachtModelService YachtModelService
     * @param charterBaseService CharterBaseService
     * @param priceMeasureService PriceMeasureService
     * @param extraServiceService ExtraServiceService
     * @param charterCompanyService CharterCompanyService
     * @param nssYachtTechnicalService YachtTechnicalService
     */
    public CloneSyncService(
            NssYachtService nssYachtService,
            SeasonService seasonService,
            NssLocationService nssLocationService,
            NssEquipmentService nssEquipmentService,
            NssYachtModelService nssYachtModelService,
            CharterBaseService charterBaseService,
            PriceMeasureService priceMeasureService,
            ExtraServiceService extraServiceService,
            CharterCompanyService charterCompanyService,
            NssYachtTechnicalService nssYachtTechnicalService
    ) {
        this.nssYachtService = nssYachtService;
        this.seasonService = seasonService;
        this.nssLocationService = nssLocationService;
        this.nssEquipmentService = nssEquipmentService;
        this.nssYachtModelService = nssYachtModelService;
        this.charterBaseService = charterBaseService;
        this.priceMeasureService = priceMeasureService;
        this.extraServiceService = extraServiceService;
        this.charterCompanyService = charterCompanyService;
        this.nssYachtTechnicalService = nssYachtTechnicalService;
    }

    /**
     * Synchronizes a list of charter bases with the local database by mapping the provided list
     * of NAUSYS_RestCharterBaseList objects to CharterBase entities and saving them.
     *
     * @param restCharterBaseList NAUSYS_RestCharterBaseList
     */
    public void syncCharterBases(NAUSYS_RestCharterBaseList restCharterBaseList) {
        List<CharterBase> bases = Optional.ofNullable(restCharterBaseList)
                .map(NAUSYS_RestCharterBaseList::getBases)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterBase::fromNausys)
                .toList();

        charterBaseService.save(bases);
    }

    /**
     * Synchronizes a list of sail types with the local database by mapping the provided
     * NAUSYS_RestSailTypeList objects to SailType entities and saving them.
     *
     * @param restSailTypeList NAUSYS_RestSailTypeList
     */
    public void syncSailTypes(NAUSYS_RestSailTypeList restSailTypeList) {
        List<NssSailType> sailTypes = Optional.ofNullable(restSailTypeList)
                .map(NAUSYS_RestSailTypeList::getSailTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtTechnical::fromNausys)
                .toList();

        nssYachtTechnicalService.saveSailTypes(sailTypes);
    }

    /**
     * Synchronizes a list of steering types with the local database by mapping the provided
     * NAUSYS_RestSteeringTypeList objects to SteeringType entities and saving them.
     *
     * @param restSteeringTypeList NAUSYS_RestSteeringTypeList
     */
    public void syncSteeringTypes(NAUSYS_RestSteeringTypeList restSteeringTypeList) {
        List<NssSteeringType> steeringTypes = Optional.ofNullable(restSteeringTypeList)
                .map(NAUSYS_RestSteeringTypeList::getSteeringTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtTechnical::fromNausys)
                .toList();

        nssYachtTechnicalService.saveSteeringTypes(steeringTypes);
    }

    /**
     * Synchronizes a list of countries by mapping the provided list of
     * NAUSYS_RestCountryList objects to Country entities and saving them.
     *
     * @param restCountryList NAUSYS_RestCountryList
     */
    public void syncCountries(NAUSYS_RestCountryList restCountryList) {
        List<NssCountry> countries = Optional.ofNullable(restCountryList)
                .map(NAUSYS_RestCountryList::getCountries)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveCountries(countries);
    }

    /**
     * Synchronizes a list of country states by mapping the provided list of
     * NAUSYS_RestCountryStateList objects and logging the action.
     *
     * @param restCountryStateList NAUSYS_RestCountryStateList
     */
    public void syncCountryStates(NAUSYS_RestCountryStateList restCountryStateList) {
        Optional.ofNullable(restCountryStateList);
    }

    /**
     * Synchronizes a list of price measures with the local database by mapping the provided
     * list of NAUSYS_RestPriceMeasureList objects to PriceMeasure entities and saving them.
     *
     * @param restPriceMeasureList NAUSYS_RestPriceMeasureList
     */
    public void syncPriceMeasures(NAUSYS_RestPriceMeasureList restPriceMeasureList) {
        List<PriceMeasure> priceMeasures = Optional.ofNullable(restPriceMeasureList)
                .map(NAUSYS_RestPriceMeasureList::getPriceMeasures)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformPriceMeasure::fromNausys)
                .toList();

        priceMeasureService.save(priceMeasures);
    }

    /**
     * Synchronizes a list of regions with the local database by mapping the provided
     * NAUSYS_RestRegionList objects to Region entities and saving them.
     *
     * @param restRegionList NAUSYS_RestRegionList
     */
    public void syncRegions(NAUSYS_RestRegionList restRegionList) {
        List<NssRegion> regions = Optional.ofNullable(restRegionList)
                .map(NAUSYS_RestRegionList::getRegions)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveRegions(regions);
    }

    /**
     * Synchronizes a list of locations with the local database by mapping the provided list
     * of NAUSYS_RestLocation objects to Location entities and saving them.
     *
     * @param restLocationList NAUSYS_RestLocationList
     */
    public void syncLocations(NAUSYS_RestLocationList restLocationList) {
        List<NssLocation> locations = Optional.ofNullable(restLocationList)
                .map(NAUSYS_RestLocationList::getLocations)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveLocations(locations);
    }

    /**
     * Synchronizes a list of yacht categories with the local database by mapping the provided
     * list of NAUSYS_RestYachtCategoryList objects to YachtCategory entities and saving them.
     *
     * @param restYachtCategoryList NAUSYS_RestYachtCategoryList
     */
    public void syncYachtCategories(NAUSYS_RestYachtCategoryList restYachtCategoryList) {
        List<NssYachtCategory> categories = Optional.ofNullable(restYachtCategoryList)
                .map(NAUSYS_RestYachtCategoryList::getCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveCategories(categories);
    }

    /**
     * Synchronizes a list of yacht builders with the local database by mapping the provided list
     * of NAUSYS_RestYachtBuilderList objects to YachtBuilder entities and saving them.
     *
     * @param restYachtBuilderList NAUSYS_RestYachtBuilderList
     */
    public void syncYachtBuilders(NAUSYS_RestYachtBuilderList restYachtBuilderList) {
        List<NssYachtBuilder> builders = Optional.ofNullable(restYachtBuilderList)
                .map(NAUSYS_RestYachtBuilderList::getBuilders)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveBuilders(builders);
    }

    /**
     * Synchronizes a list of yacht models with the local database by mapping the provided list
     * of NAUSYS_RestYachtModelList objects to YachtModel entities and saving them.
     *
     * @param restYachtModelList NAUSYS_RestYachtModelList
     */
    public void syncYachtModels(NAUSYS_RestYachtModelList restYachtModelList) {
        List<NssYachtModel> models = Optional.ofNullable(restYachtModelList)
                .map(NAUSYS_RestYachtModelList::getModels)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveModels(models);
    }

    /**
     * Synchronizes a list of extra services with the local database by mapping the provided
     * list of NAUSYS_RestServiceList objects to ExtraService entities and saving them.
     *
     * @param restServiceList NAUSYS_RestServiceList
     */
    public void syncServices(NAUSYS_RestServiceList restServiceList) {
        List<ExtraService> services = Optional.ofNullable(restServiceList)
                .map(NAUSYS_RestServiceList::getServices)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformService::fromNausys)
                .toList();

        extraServiceService.save(services);
    }

    /**
     * Synchronizes a list of equipment categories with the local database by mapping the provided list
     * of NAUSYS_RestEquipmentCategoryList objects to EquipmentCategory entities and saving them.
     *
     * @param restEquipmentCategoryList NAUSYS_RestEquipmentCategoryList
     */
    public void syncEquipmentCategories(NAUSYS_RestEquipmentCategoryList restEquipmentCategoryList) {
        List<NssEquipmentCategory> equipmentCategories = Optional.ofNullable(restEquipmentCategoryList)
                .map(NAUSYS_RestEquipmentCategoryList::getEquipmentCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssEquipment::fromNausys)
                .toList();

        nssEquipmentService.saveCategories(equipmentCategories);
    }

    /**
     * Synchronizes a list of equipment with the local database by mapping the provided list
     * of NAUSYS_RestEquipmentList objects to Equipment entities and saving them.
     *
     * @param restEquipmentList NAUSYS_RestEquipmentList
     */
    public void syncEquipment(NAUSYS_RestEquipmentList restEquipmentList) {
        List<NssEquipment> equipment = Optional.ofNullable(restEquipmentList)
                .map(NAUSYS_RestEquipmentList::getEquipment)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssEquipment::fromNausys)
                .toList();

        nssEquipmentService.saveEquipment(equipment);
    }

    /**
     * Synchronizes a list of charter companies with the local database by mapping the provided
     * list of NAUSYS_RestCharterCompanyList objects to CharterCompany entities and saving them.
     *
     * @param restCharterCompanyList NAUSYS_RestCharterCompanyList
     */
    public void syncCharterCompanies(NAUSYS_RestCharterCompanyList restCharterCompanyList) {
        List<CharterCompany> companies = Optional.ofNullable(restCharterCompanyList)
                .map(NAUSYS_RestCharterCompanyList::getCompanies)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterCompany::fromNausys)
                .toList();

        charterCompanyService.save(companies);
    }

    /**
     * Synchronizes a list of seasons with the local database by mapping the provided
     * NAUSYS_RestSeasonList objects to Season entities and saving them.
     *
     * @param restSeasonList NAUSYS_RestSeasonList
     */
    public void syncSeasons(NAUSYS_RestSeasonList restSeasonList) {
        List<NAUSYS_RestSeason> seasonList = Optional.ofNullable(restSeasonList)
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
    }

    /**
     * Synchronizes yacht data from the provided NAUSYS_RestYachtList object and saves the processed data
     * into different categories such as yachts, equipment, seasons, prices, services, and additional equipment.
     *
     * @param restYachtList NAUSYS_RestYachtList
     */
    public void syncYachts(NAUSYS_RestYachtList restYachtList) {

        List<NAUSYS_RestYacht> restYachts = Optional.ofNullable(restYachtList)
                .map(NAUSYS_RestYachtList::getYachts)
                .stream()
                .flatMap(Collection::stream)
                .toList();

        List<NssYacht> nssYacht = restYachts
                .stream()
                .map(TransformNssYacht::fromNausys)
                .toList();

        List<NssYachtEquipmentAssoc> equipmentAssocs = restYachts
                .stream()
                .flatMap(yacht ->
                    yacht.getStandardYachtEquipment().stream()
                        .filter(equipment -> !equipment.getEquipmentId().equals(1411503L))
                        .map(equipment -> TransformNssEquipment.fromNausys(yacht.getId(), equipment))
                )
                .toList();

        List<YachtSeason> seasons = restYachts
                .stream()
                .flatMap(yacht -> yacht.getSeasonSpecificData()
                    .stream()
                    .map(season -> TransformNssYacht.fromNausys(yacht.getId(), season))
                )
                .toList();

        List<NssYachtPrice> prices = restYachts.stream()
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
                            .map(price -> TransformNssYacht.fromNausys(id, price));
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
                            .map(service -> TransformNssYacht.fromNausys(id, service));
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
                            .map(additionalEquipment -> TransformNssYacht.fromNausys(id, additionalEquipment));
                    })
                )
                .toList();

        nssYachtService.saveYachts(nssYacht);
        nssYachtService.saveEquipment(equipmentAssocs);
        nssYachtService.saveSeasons(seasons);
        nssYachtService.savePrices(prices);
        nssYachtService.saveServices(services);
        nssYachtService.saveAdditionalEquipment(additionalYachtEquipment);
    }
}
