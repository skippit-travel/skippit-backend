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

    public void syncCharterBases(NAUSYS_RestCharterBaseList restCharterBaseList) {
        List<CharterBase> bases = Optional.ofNullable(restCharterBaseList)
                .map(NAUSYS_RestCharterBaseList::getBases)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterBase::fromNausys)
                .toList();

        charterBaseService.save(bases);
    }

    public void syncSailTypes(NAUSYS_RestSailTypeList restSailTypeList) {
        List<NssSailType> sailTypes = Optional.ofNullable(restSailTypeList)
                .map(NAUSYS_RestSailTypeList::getSailTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtTechnical::fromNausys)
                .toList();

        nssYachtTechnicalService.saveSailTypes(sailTypes);
    }

    public void syncSteeringTypes(NAUSYS_RestSteeringTypeList restSteeringTypeList) {
        List<NssSteeringType> steeringTypes = Optional.ofNullable(restSteeringTypeList)
                .map(NAUSYS_RestSteeringTypeList::getSteeringTypes)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtTechnical::fromNausys)
                .toList();

        nssYachtTechnicalService.saveSteeringTypes(steeringTypes);
    }

    public void syncCountries(NAUSYS_RestCountryList restCountryList) {
        List<NssCountry> countries = Optional.ofNullable(restCountryList)
                .map(NAUSYS_RestCountryList::getCountries)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveCountries(countries);
    }

    public void syncPriceMeasures(NAUSYS_RestPriceMeasureList restPriceMeasureList) {
        List<PriceMeasure> priceMeasures = Optional.ofNullable(restPriceMeasureList)
                .map(NAUSYS_RestPriceMeasureList::getPriceMeasures)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformPriceMeasure::fromNausys)
                .toList();

        priceMeasureService.save(priceMeasures);
    }

    public void syncRegions(NAUSYS_RestRegionList restRegionList) {
        List<NssRegion> regions = Optional.ofNullable(restRegionList)
                .map(NAUSYS_RestRegionList::getRegions)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveRegions(regions);
    }

    public void syncLocations(NAUSYS_RestLocationList restLocationList) {
        List<NssLocation> locations = Optional.ofNullable(restLocationList)
                .map(NAUSYS_RestLocationList::getLocations)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssLocation::fromNausys)
                .toList();

        nssLocationService.saveLocations(locations);
    }

    public void syncYachtCategories(NAUSYS_RestYachtCategoryList restYachtCategoryList) {
        List<NssYachtCategory> categories = Optional.ofNullable(restYachtCategoryList)
                .map(NAUSYS_RestYachtCategoryList::getCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveCategories(categories);
    }

    public void syncYachtBuilders(NAUSYS_RestYachtBuilderList restYachtBuilderList) {
        List<NssYachtBuilder> builders = Optional.ofNullable(restYachtBuilderList)
                .map(NAUSYS_RestYachtBuilderList::getBuilders)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveBuilders(builders);
    }

    public void syncYachtModels(NAUSYS_RestYachtModelList restYachtModelList) {
        List<NssYachtModel> models = Optional.ofNullable(restYachtModelList)
                .map(NAUSYS_RestYachtModelList::getModels)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssYachtModel::fromNausys)
                .toList();

        nssYachtModelService.saveModels(models);
    }

    public void syncServices(NAUSYS_RestServiceList restServiceList) {
        List<ExtraService> services = Optional.ofNullable(restServiceList)
                .map(NAUSYS_RestServiceList::getServices)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformService::fromNausys)
                .toList();

        extraServiceService.save(services);
    }

    public void syncEquipmentCategories(NAUSYS_RestEquipmentCategoryList restEquipmentCategoryList) {
        List<NssEquipmentCategory> equipmentCategories = Optional.ofNullable(restEquipmentCategoryList)
                .map(NAUSYS_RestEquipmentCategoryList::getEquipmentCategories)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssEquipment::fromNausys)
                .toList();

        nssEquipmentService.saveCategories(equipmentCategories);
    }

    public void syncEquipment(NAUSYS_RestEquipmentList restEquipmentList) {
        List<NssEquipment> equipment = Optional.ofNullable(restEquipmentList)
                .map(NAUSYS_RestEquipmentList::getEquipment)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformNssEquipment::fromNausys)
                .toList();

        nssEquipmentService.saveEquipment(equipment);
    }

    public void syncCharterCompanies(NAUSYS_RestCharterCompanyList restCharterCompanyList) {
        List<CharterCompany> companies = Optional.ofNullable(restCharterCompanyList)
                .map(NAUSYS_RestCharterCompanyList::getCompanies)
                .stream()
                .flatMap(Collection::stream)
                .map(TransformCharterCompany::fromNausys)
                .toList();

        charterCompanyService.save(companies);
    }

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
