package com.skippit.provider;

import com.skippit.yacht.CharterType;
import com.skippit.common.DateUtils;
import com.skippit.location.Place;
import com.skippit.yacht.Equipment;
import com.skippit.yacht.SailType;
import com.skippit.yacht.SteeringType;
import com.skippit.yacht.VesselEquipment;
import com.skippit.yacht.YachtImage;
import com.skippit.yacht.YachtModel;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Optional;

public class TransformLocalYacht {
    private TransformLocalYacht() {}

    public static SuppliedYacht toSupplied(LocalYachtDto dto, Place departure, EntityManager entityManager) {
        List<String> photos = Objects.requireNonNullElse(dto.photos(), List.of());
        List<LocalYachtDto.Equipment> equipment = Objects.requireNonNullElse(dto.equipment(), List.of());
        if (equipment.stream().map(LocalYachtDto.Equipment::id).distinct().count() < equipment.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yacht " + dto.key() + " lists the same equipment twice");
        }
        List<LocalYachtDto.Rate> rates = Objects.requireNonNullElse(dto.rates(), List.of());
        if (rates.stream().anyMatch(rate -> rate.from().isAfter(rate.to()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yacht " + dto.key() + " has a rate that ends before it starts");
        }
        if (dto.minDays() != null && dto.maxDays() != null && dto.minDays() > dto.maxDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yacht " + dto.key() + " has more minimum days than maximum days");
        }
        if (rates.stream().anyMatch(rate -> !YachtImporter.CURRENCY.equals(rate.currency()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yacht " + dto.key() + " has rates in another currency than " + YachtImporter.CURRENCY);
        }
        return new SuppliedYacht(
                dto.key(),
                dto.operator() == null ? null : new SuppliedYacht.Operator(dto.operator().key(), dto.operator().name(), dto.operator().phone(), dto.operator().email()),
                new SuppliedYacht.Specs(
                        dto.name(),
                        find(entityManager, YachtModel.class, dto.model()),
                        find(entityManager, SailType.class, dto.sailType()),
                        find(entityManager, SteeringType.class, dto.steeringType()),
                        dto.draught(),
                        dto.enginePower(),
                        null,
                        dto.fuelTank(),
                        dto.waterTank(),
                        dto.wc(),
                        dto.cabins(),
                        dto.berths(),
                        equipment.stream()
                                .map(item -> new VesselEquipment(find(entityManager, Equipment.class, item.id()), item.quantity()))
                                .toList()
                ),
                dto.maxPersons(),
                photos.isEmpty() ? null : photos.getFirst(),
                photos.stream().map(src -> YachtImage.builder().src(src).build()).toList(),
                CharterType.BAREBOAT,
                List.of(SuppliedYacht.Schedule.anyTime(
                        departure,
                        dto.checkInTime(),
                        dto.checkOutTime(),
                        Objects.requireNonNullElse(dto.checkInDays(), Set.of()),
                        Objects.requireNonNullElse(dto.checkOutDays(), Set.of())
                )),
                rates.stream()
                        .flatMap(rate -> DateUtils.getDateRangeInclusive(rate.from(), rate.to()).stream()
                                .map(date -> new SuppliedYacht.Rate(date, rate.amount(), rate.currency())))
                        .toList(),
                dto.requireApproval(),
                dto.minDays(),
                dto.maxDays()
        );
    }

    private static <T> T find(EntityManager entityManager, Class<T> type, Long id) {
        if (id == null) return null;
        return Optional.ofNullable(entityManager.find(type, id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown " + type.getSimpleName() + " " + id));
    }
}
