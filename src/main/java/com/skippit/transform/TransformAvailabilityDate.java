package com.skippit.transform;

import com.skippit.dto.availability.AvailabilityDateDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.utils.DateUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TransformAvailabilityDate {
    private TransformAvailabilityDate() {}

    public static List<AvailabilityDate> get(Availability availability, LocalDate startDate, LocalDate endDate, Integer amount, Integer discount) {
        return DateUtils.getDateRangeInclusive(startDate, endDate)
                .stream()
                .map(date -> AvailabilityDate.builder()
                    .date(date)
                    .amount(amount)
                    .discount(discount)
                    .availability(availability)
                    .build()
                )
                .toList();
    }

    public static List<AvailabilityDate> get(Availability availability, LocalDate startDate, LocalDate endDate, Integer amount, Integer discount, Map<Long, AvailabilityDate> datesMap) {
        return DateUtils.getDateRangeInclusive(startDate, endDate)
                .stream()
                .map(date -> AvailabilityDate.builder()
                        .id(getDateId(date.toEpochDay(), datesMap))
                        .date(date)
                        .amount(amount)
                        .discount(discount)
                        .availability(availability)
                        .build()
                )
                .toList();
    }

    private static Long getDateId(Long date, Map<Long, AvailabilityDate> map) {
        if (map == null) return null;
        else if (map.get(date) == null) return null;
        else return map.get(date).getId();
    }

    public static AvailabilityDate fromDto(AvailabilityDateDto dto) {
        return AvailabilityDate.builder()
                .id(dto.getId())
                .date(dto.getDate())
                .amount(dto.getAmount())
                .discount(dto.getDiscount())
                .build();
    }

    public static AvailabilityDate fromDto(Availability availability, AvailabilityDateDto dto) {
        return AvailabilityDate.builder()
                .id(dto.getId())
                .date(dto.getDate())
                .amount(dto.getAmount())
                .discount(dto.getDiscount())
                .availability(availability)
                .build();
    }

    public static AvailabilityDateDto toDto(AvailabilityDate date) {
        return AvailabilityDateDto.builder()
                .id(date.getId())
                .date(date.getDate())
                .amount(date.getAmount())
                .discount(date.getDiscount())
                .amountFinal(applyDiscount(date.getAmount(), date.getDiscount()))
                .build();
    }

    private static Integer applyDiscount(Integer amount, Integer discount) {
        if (discount == null || discount == 0) return amount;
        return amount - amount * discount / 100;
    }
}
