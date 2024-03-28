package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.availability.Availability;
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
}
