package com.tnt.skipper.transform;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;

import java.time.LocalDate;

public class TransformAvailabilityDate {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformAvailabilityDate() {}

    public static AvailabilityDate fromDto(AvailabilityPeriod period, LocalDate date) {
        return AvailabilityDate.builder()
                .date(date)
                .availabilityPeriod(period)
                .build();
    }
}
