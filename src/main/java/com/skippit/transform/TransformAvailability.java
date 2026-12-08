package com.skippit.transform;

import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.base.Status;
import com.skippit.model.product.Product;
import com.skippit.model.product.crew.Crew;
import com.skippit.utils.DateUtils;

import java.time.LocalDate;
import java.util.HashSet;

public class TransformAvailability {
    private TransformAvailability() {}

    public static Availability get(Long id, Product product) {
        return Availability.builder()
                .id(id)
                .status(Status.AVAILABLE)
                .product(product)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

    public static Availability get(Crew crew) {
        return Availability.builder()
                .status(Status.AVAILABLE)
                .product(crew)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

    public static void copyOptionsFromDto(Availability availability, AvailabilityDto dto) {
        availability.setMinDays(dto.getMinDays());
        availability.setMaxDays(dto.getMaxDays());
        availability.setRequireApproval(dto.getRequireApproval());
    }

    public static AvailabilityDto toDto(Availability availability, boolean includeDates, String timezone) {
        var toBeTransformed = availability != null ? availability : new Availability();

        AvailabilityDto dto = AvailabilityDto.builder()
                .id(toBeTransformed.getId())
                .minDays(toBeTransformed.getMinDays())
                .maxDays(toBeTransformed.getMaxDays())
                .requireApproval(toBeTransformed.getRequireApproval())
                .build();

        if (includeDates) {
            LocalDate now = DateUtils.nowZoned(timezone);
            dto.setDates(
                toBeTransformed.getDates()
                    .stream()
                    .filter(date -> !date.getDate().isBefore(now))
                    .map(TransformAvailabilityDate::toDto)
                    .toList()
            );
        }
        return dto;
    }
}
