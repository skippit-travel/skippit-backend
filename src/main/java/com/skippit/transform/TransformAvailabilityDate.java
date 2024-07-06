package com.skippit.transform;

import com.skippit.dto.availability.AvailabilityDateDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.utils.DateUtils;
import com.skippit.utils.booking.PricingUtils;

import java.time.LocalDate;
import java.util.List;

public class TransformAvailabilityDate {

    /**
     * Private constructor to hide the public implicit one
     */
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
                .amountFinal(PricingUtils.calculateDiscount(date.getAmount(), date.getDiscount()))
                .build();
    }
}
