package com.skippit.nausys;

import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.location.Location;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.*;
import com.skippit.nausys.dto.NAUSYS_RestYacht;
import com.skippit.nausys.dto.NAUSYS_RestYachtList;
import com.skippit.nausys.util.transform.migrate.TransformMigrateEquipment;
import com.skippit.nausys.util.transform.migrate.TransformMigrateYacht;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.location.LocationService;
import com.skippit.service.product.yacht.*;
import com.skippit.transform.TransformAvailability;
import com.skippit.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MigrateSyncService {

    private final YachtService yachtService;
    private final LocationService locationService;
    private final SailTypeService sailTypeService;
    private final EquipmentService equipmentService;
    private final YachtModelService yachtModelService;
    private final SteeringTypeService steeringTypeService;
    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param yachtService YachtService
     * @param locationService LocationService
     * @param sailTypeService SailTypeService
     * @param equipmentService EquipmentService
     * @param yachtModelService YachtModelService
     * @param steeringTypeService SteeringTypeService
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public MigrateSyncService(
            YachtService yachtService,
            LocationService locationService,
            SailTypeService sailTypeService,
            EquipmentService equipmentService,
            YachtModelService yachtModelService,
            SteeringTypeService steeringTypeService,
            AvailabilityService availabilityService
    ) {
        this.yachtService = yachtService;
        this.locationService = locationService;
        this.sailTypeService = sailTypeService;
        this.equipmentService = equipmentService;
        this.yachtModelService = yachtModelService;
        this.steeringTypeService = steeringTypeService;
        this.availabilityService = availabilityService;
    }

    /**
     * Synchronizes yachts from the NAUSYS system with the local database. The method performs the following steps:
     * - Extracts yachts from the provided NAUSYS_RestYachtList
     * - Finds local yacht records based on the NAUSYS external IDs
     * - Transforms and updates existing or creates new yacht records
     * - Saves the transformed yacht records
     * - Creates and saves availability records for each yacht
     * - Transforms and saves availability dates and prices
     *
     * @param restYachtList NAUSYS_RestYachtList
     */
    public void syncYachts(NAUSYS_RestYachtList restYachtList) {

        List<NAUSYS_RestYacht> restYachts = Optional.ofNullable(restYachtList)
                .map(NAUSYS_RestYachtList::getYachts)
                .stream()
                .flatMap(Collection::stream)
                .toList();

        List<String> nausysIds = restYachts.stream()
                .map(NAUSYS_RestYacht::getId)
                .map(String::valueOf)
                .toList();

        Map<Long, Yacht> oldYachtsMap = yachtService.findAllByExternalId(nausysIds)
                .stream()
                .collect(Collectors.toMap(yacht -> Long.valueOf(yacht.getExternalSource().getId()), yacht -> yacht));

        Map<Long, YachtModel> modelMappings = yachtModelService.getMappings(BookingManagerSource.NAUSYS);
        Map<Long, SailType> sailTypeMappings = sailTypeService.getMappings(BookingManagerSource.NAUSYS);
        Map<Long, SteeringType> steeringTypeMappings = steeringTypeService.getMappings(BookingManagerSource.NAUSYS);
        Map<Long, Location> locationMappings = locationService.getMappings(BookingManagerSource.NAUSYS);

        // Transform and save Yacht
        List<Yacht> yachts = restYachts
                .stream()
                // When a yacht already exists for the nausys id, set the local product id
                // That way we update the existing record instead of creating a new one
                .map(nausysRestYacht -> TransformMigrateYacht.toYacht(
                        nausysRestYacht,
                        Optional.ofNullable(oldYachtsMap.get(nausysRestYacht.getId())).map(Yacht::getId).orElse(null),
                        modelMappings.get(nausysRestYacht.getYachtModelId()),
                        sailTypeMappings.get(nausysRestYacht.getSailTypeId()),
                        steeringTypeMappings.get(nausysRestYacht.getSteeringTypeId()),
                        locationMappings.get(nausysRestYacht.getLocationId())
                ))
                .toList();
        yachts = yachtService.saveAll(yachts);


        // For each yacht, create and save equipment
        Map<Long, Equipment> equipmentMappings = equipmentService.getMappings(BookingManagerSource.NAUSYS);
        Map<Long, List<YachtEquipmentAssoc>> yachtToEquipmentMap = yachtService.getEquipmentForYachtIds(yachts.stream().map(Yacht::getId).toList());
        Map<String, Yacht> nausysIdToYachtMap = yachts.stream().collect(Collectors.toMap(yacht -> yacht.getExternalSource().getId(), yacht -> yacht));

        List<YachtEquipmentAssoc> yachtEquipmentToDelete = yachts.stream()
                .map(yacht -> yachtToEquipmentMap.get(yacht.getId()))
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .toList();

        List<YachtEquipmentAssoc> equipmentAssocs = restYachts
                .stream()
                .flatMap(restYacht -> restYacht.getStandardYachtEquipment()
                    .stream()
                    .map(restEquipment -> TransformMigrateEquipment.fromNausys(
                        restEquipment,
                        nausysIdToYachtMap.get(restYacht.getId().toString()),
                        equipmentMappings.get(restEquipment.getEquipmentId())
                    ))
                    .filter(Objects::nonNull)
                )
                .toList();
        yachtService.deleteEquipment(yachtEquipmentToDelete);
        yachtService.saveEquipment(equipmentAssocs);

        // Create a map with the old availabilities to preserve availability IDs
        Map<Long, Availability> oldAvailabilitiesMap = availabilityService.findAllByProductIds(yachts.stream().map(Yacht::getId).toList())
                .stream()
                .collect(Collectors.toMap(availability -> availability.getProduct().getId(), availability -> availability));

        // For each yacht, create and save/update an availability
        List<Availability> availabilities = yachts
                .stream()
                // When an availability already exists for the yacht, set the local availability id
                // That way we update the existing record instead of creating a new one
                .map(yacht -> TransformAvailability.get(
                        Optional.ofNullable(oldAvailabilitiesMap.get(yacht.getId())).map(Availability::getId).orElse(null),
                        yacht
                ))
                .toList();
        availabilities = availabilityService.save(availabilities);

        // Create a set of (nausysId, date) pairs from the incoming prices.
        // This will be used to compare local availability, to calculate which AvailabilityDates to delete
        Set<Tuple2<Long, LocalDate>> dateTupleSet = restYachts.stream()
                .flatMap(nausysYacht -> nausysYacht.getSeasonSpecificData().stream().map(season -> Tuples.of(nausysYacht.getId(), season)))
                .flatMap(nausysId_season -> nausysId_season.getT2().getPrices().stream().map(price -> Tuples.of(nausysId_season.getT1(), price)))
                .flatMap(nausysId_date -> DateUtils.getDateRangeInclusive(nausysId_date.getT2().getDateFrom(), nausysId_date.getT2().getDateTo()).stream().map(date -> Tuples.of(nausysId_date.getT1(), date)))
                .collect(Collectors.toSet());

        // Create a map with the old dates to preserve date IDs, keeping one date per day
        Map<Long, Map<Long, AvailabilityDate>> datesMap = availabilities.stream()
                .flatMap(availability -> availability.getDates().stream())
                .collect(Collectors.groupingBy(
                        date -> date.getAvailability().getId(),
                        Collectors.toMap(date -> date.getDate().toEpochDay(), date -> date, (kept, duplicate) -> kept)
                ));

        // Compare incoming prices and calculate which availability dates to delete, including duplicates of a kept date
        List<Long> datesToDelete = availabilities.stream()
                .flatMap(availability -> availability.getDates().stream())
                .filter(date -> !dateTupleSet.contains(Tuples.of(Long.valueOf(date.getAvailability().getProduct().getExternalSource().getId()), date.getDate()))
                        || !datesMap.get(date.getAvailability().getId()).get(date.getDate().toEpochDay()).getId().equals(date.getId()))
                .map(AvailabilityDate::getId)
                .toList();
        availabilityService.deleteDates(datesToDelete);

        // Create a map with the updated availabilities to user their IDs in availability dates
        Map<Long, Availability> availabilityMap = availabilities
                .stream()
                .collect(Collectors.toMap(availability -> Long.valueOf(availability.getProduct().getExternalSource().getId()), availability -> availability));

        // Transform and save the availability dates and prices
        List<AvailabilityDate> dates = restYachts
                .stream()
                .flatMap(nausysYacht -> {
                    Availability availability = availabilityMap.get(nausysYacht.getId());
                    return TransformMigrateYacht.toAvailabilityDates(nausysYacht, availability, datesMap).stream();
                })
                .toList();
        availabilityService.saveDates(dates);
    }
}
