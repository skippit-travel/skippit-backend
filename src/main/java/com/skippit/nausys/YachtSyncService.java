package com.skippit.nausys;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.TransformAvailability;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.location.Location;
import com.skippit.nausys.dto.NAUSYS_RestYacht;
import com.skippit.product.BookingManagerSource;
import com.skippit.yacht.*;
import com.skippit.yacht.YachtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class YachtSyncService {
    private final YachtService yachtService;
    private final NausysMappings mappings;
    private final AvailabilityService availabilityService;

    public YachtSyncService(YachtService yachtService, NausysMappings mappings, AvailabilityService availabilityService) {
        this.yachtService = yachtService;
        this.mappings = mappings;
        this.availabilityService = availabilityService;
    }

    public void syncYachts(Long companyId, List<NAUSYS_RestYacht> restYachts) {
        List<String> nausysIds = restYachts.stream()
                .map(NAUSYS_RestYacht::getId)
                .map(String::valueOf)
                .toList();

        Map<Long, Yacht> oldYachtsMap = yachtService.findAllByExternalId(nausysIds)
                .stream()
                .collect(Collectors.toMap(yacht -> Long.valueOf(yacht.getExternalSource().getId()), yacht -> yacht));

        Map<Long, YachtModel> modelMappings = mappings.find(NausysMappings.YACHT_MODEL);
        Map<Long, SailType> sailTypeMappings = mappings.find(NausysMappings.SAIL_TYPE);
        Map<Long, SteeringType> steeringTypeMappings = mappings.find(NausysMappings.STEERING_TYPE);
        Map<Long, Location> locationMappings = mappings.find(NausysMappings.LOCATION);

        List<Yacht> yachts = restYachts
                .stream()
                // When a yacht already exists for the nausys id, set the local product id
                // That way we update the existing record instead of creating a new one
                .map(nausysRestYacht -> TransformMigrateYacht.toYacht(
                        nausysRestYacht,
                        companyId,
                        Optional.ofNullable(oldYachtsMap.get(nausysRestYacht.getId())).map(Yacht::getId).orElse(null),
                        modelMappings.get(nausysRestYacht.getYachtModelId()),
                        sailTypeMappings.get(nausysRestYacht.getSailTypeId()),
                        steeringTypeMappings.get(nausysRestYacht.getSteeringTypeId()),
                        locationMappings.get(nausysRestYacht.getLocationId())
                ))
                .toList();
        yachts = yachtService.saveAll(yachts);

        Map<Long, Equipment> equipmentMappings = mappings.find(NausysMappings.EQUIPMENT);
        Map<Long, List<YachtEquipmentAssoc>> yachtToEquipmentMap = yachtService.getEquipmentForYachtIds(yachts.stream().map(Yacht::getId).toList());
        Map<String, Yacht> nausysIdToYachtMap = yachts.stream().collect(Collectors.toMap(yacht -> yacht.getExternalSource().getId(), yacht -> yacht));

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
        Set<YachtEquipmentAssoc.ID> syncedEquipment = equipmentAssocs.stream()
                .map(YachtEquipmentAssoc::getId)
                .collect(Collectors.toSet());

        List<YachtEquipmentAssoc> yachtEquipmentToDelete = yachts.stream()
                .map(yacht -> yachtToEquipmentMap.get(yacht.getId()))
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(assoc -> !syncedEquipment.contains(assoc.getId()))
                .toList();
        yachtService.deleteEquipment(yachtEquipmentToDelete);
        yachtService.saveEquipment(equipmentAssocs);

        Map<Long, Availability> oldAvailabilitiesMap = availabilityService.findAllByProductIds(yachts.stream().map(Yacht::getId).toList())
                .stream()
                .collect(Collectors.toMap(availability -> availability.getProduct().getId(), availability -> availability));
        List<AvailabilityDate> oldDates = oldAvailabilitiesMap.values().stream()
                .flatMap(availability -> availability.getDates().stream())
                .toList();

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

        Set<NausysYachtDate> pricedDates = restYachts.stream()
                .flatMap(nausysYacht -> nausysYacht.getSeasonSpecificData().stream()
                        .flatMap(season -> season.getPrices().stream())
                        .flatMap(price -> DateUtils.getDateRangeInclusive(price.getDateFrom(), price.getDateTo()).stream())
                        .map(date -> new NausysYachtDate(nausysYacht.getId(), date)))
                .collect(Collectors.toSet());

        // Create a map with the old dates to preserve date IDs, keeping one date per day
        Map<Long, Map<Long, AvailabilityDate>> datesMap = oldDates.stream()
                .collect(Collectors.groupingBy(
                        date -> date.getAvailability().getId(),
                        Collectors.toMap(date -> date.getDate().toEpochDay(), date -> date, (kept, duplicate) -> kept)
                ));

        // Compare incoming prices and calculate which availability dates to delete, including duplicates of a kept date
        List<Long> datesToDelete = oldDates.stream()
                .filter(date -> !pricedDates.contains(new NausysYachtDate(Long.valueOf(date.getAvailability().getProduct().getExternalSource().getId()), date.getDate()))
                        || !datesMap.get(date.getAvailability().getId()).get(date.getDate().toEpochDay()).getId().equals(date.getId()))
                .map(AvailabilityDate::getId)
                .toList();
        availabilityService.deleteDates(datesToDelete);

        Map<Long, Availability> availabilityMap = availabilities
                .stream()
                .collect(Collectors.toMap(availability -> Long.valueOf(availability.getProduct().getExternalSource().getId()), availability -> availability));

        List<AvailabilityDate> dates = restYachts
                .stream()
                .flatMap(nausysYacht -> {
                    Availability availability = availabilityMap.get(nausysYacht.getId());
                    return TransformMigrateYacht.toAvailabilityDates(nausysYacht, availability, datesMap).stream();
                })
                .toList();
        availabilityService.saveDates(dates);

        retireYachtsMissingFrom(companyId, new HashSet<>(nausysIds));
    }

    private void retireYachtsMissingFrom(Long companyId, Set<String> nausysIds) {
        yachtService.findAllActiveFromCompany(BookingManagerSource.NAUSYS, companyId.toString()).stream()
                .filter(yacht -> !nausysIds.contains(yacht.getExternalSource().getId()))
                .forEach(yacht -> yacht.setStatus(Status.DELETED));
    }

    private record NausysYachtDate(Long nausysId, LocalDate date) {}
}
