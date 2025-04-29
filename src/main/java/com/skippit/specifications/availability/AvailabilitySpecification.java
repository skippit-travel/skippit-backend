package com.skippit.specifications.availability;

import com.querydsl.core.BooleanBuilder;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.QAvailability;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class AvailabilitySpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private AvailabilitySpecification() {}

    public static Specification<Availability> validateMinMaxDays(Path<Availability> availability, Integer daysCount) {
        return (root, query, builder) -> {

            Predicate minDays = builder.or(
                    availability.get("minDays").isNull(),
                    builder.lessThanOrEqualTo(availability.get("minDays"), daysCount)
            );

            Predicate maxDays = builder.or(
                    availability.get("maxDays").isNull(),
                    builder.greaterThanOrEqualTo(availability.get("maxDays"), daysCount)
            );

            return builder.and(minDays, maxDays);
        };
    }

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
