package com.skippit.nausys;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.TransformAvailabilityDate;
import com.skippit.common.Status;
import com.skippit.location.Location;
import com.skippit.nausys.dto.NAUSYS_RestYacht;
import com.skippit.nausys.dto.NAUSYS_RestYachtCheckInPeriod;
import com.skippit.product.BookingManagerSource;
import com.skippit.product.ExternalSource;
import com.skippit.storage.TransformFile;
import com.skippit.yacht.SailType;
import com.skippit.yacht.SteeringType;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtModel;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransformMigrateYacht {
    private TransformMigrateYacht() {}

    public static Yacht toYacht(NAUSYS_RestYacht nausysYacht, Long companyId, Long productId, YachtModel model, SailType sailType, SteeringType steeringType, Location location) {
        Optional<NAUSYS_RestYachtCheckInPeriod> checkInPeriod = nausysYacht.getCheckInPeriods()
                .stream()
                .findFirst();

        return Yacht.builder()
                .id(productId)
                .status(Status.ACTIVE)
                .name(nausysYacht.getName())
                .draught(nausysYacht.getDraft())
                .enginePower(nausysYacht.getEnginePower())
                .genoaTypeId(nausysYacht.getGenoaTypeId())
                .fuelTank(nausysYacht.getFuelTank())
                .waterTank(nausysYacht.getWaterTank())
                .wc(nausysYacht.getWc())
                .cabins(nausysYacht.getCabins())
                .berths(nausysYacht.getBerthsTotal())
                .maxPersons(nausysYacht.getMaxPersons())
                .checkInTime(checkInPeriod
                        .map(NAUSYS_RestYachtCheckInPeriod::getCheckInTime)
                        .orElse(null)
                )
                .checkOutTime(checkInPeriod
                        .map(NAUSYS_RestYachtCheckInPeriod::getCheckOutTime)
                        .orElse(null)
                )
                .checkInDays(checkInPeriod
                        .map(NAUSYS_RestYachtCheckInPeriod::getCheckInDays)
                        .orElse(List.of())
                )
                .checkOutDays(checkInPeriod
                        .map(NAUSYS_RestYachtCheckInPeriod::getCheckOutDays)
                        .orElse(List.of())
                )
                .mainImage(nausysYacht.getMainPictureUrl())
                .images(nausysYacht.getPictures().stream()
                        .map(TransformFile::toYachtImage)
                        .toList()
                )
                .model(model)
                .sailType(sailType)
                .steeringType(steeringType)
                .location(location)
                .externalSource(new ExternalSource(nausysYacht.getId().toString(), BookingManagerSource.NAUSYS, companyId.toString()))
                .build();
    }

    public static List<AvailabilityDate> toAvailabilityDates(NAUSYS_RestYacht nausysYacht, Availability availability, Map<Long, Map<Long, AvailabilityDate>> datesMap) {
        return nausysYacht.getSeasonSpecificData().stream()
                .flatMap(season -> season.getPrices().stream())
                // A DAILY price is set for exact days inside a WEEKLY period, so it must win: sort it last, the merge keeps the last
                .sorted(Comparator.comparing(price -> "DAILY".equals(price.getType())))
                .flatMap(price -> TransformAvailabilityDate.get(
                        availability,
                        price.getDateFrom(),
                        price.getDateTo(),
                        getAmount(price.getPrice(), price.getType()),
                        0,
                        datesMap.get(availability.getId())
                ).stream())
                .collect(Collectors.toMap(AvailabilityDate::getDate, date -> date, (earlier, later) -> later))
                .values()
                .stream()
                .toList();
    }

    public static Integer getAmount(Float price, String type) {
        if ("WEEKLY".equals(type)) {
            return Math.round(price * 100 / 7);
        }
        else if ("DAILY".equals(type)) {
            return Math.round(price * 100);
        }
        return Math.round(price * 100);
    }
}
