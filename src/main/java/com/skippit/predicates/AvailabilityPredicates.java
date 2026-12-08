package com.skippit.predicates;

import com.querydsl.core.BooleanBuilder;
import com.skippit.model.availability.QAvailability;

public class AvailabilityPredicates {
    private AvailabilityPredicates() {}

    public static BooleanBuilder validateMinMaxDays(QAvailability availability, Integer daysCount) {
        BooleanBuilder minDaysFilters = new BooleanBuilder()
                .or(availability.minDays.isNull())
                .or(availability.minDays.loe(daysCount));
        BooleanBuilder maxDaysFilters = new BooleanBuilder()
                .or(availability.maxDays.isNull())
                .or(availability.maxDays.goe(daysCount));

        return new BooleanBuilder()
                .and(minDaysFilters)
                .and(maxDaysFilters);
    }
}
