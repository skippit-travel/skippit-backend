package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.specifications.BookingSpecification;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityPeriodSpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private AvailabilityPeriodSpecification() {}

    public static Specification<AvailabilityPeriod> isAvailable() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.AVAILABLE);
    }

    public static Specification<AvailabilityPeriod> forAccount(Long account) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("availability").get("account").get("id"), account);
    }

    public static Specification<AvailabilityPeriod> validateMinMaxDays(Integer days) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);

            Join<AvailabilityPeriod, Availability> configJoin = root.join("availability", JoinType.LEFT);

            Predicate minDays = criteriaBuilder.or(
                    configJoin.get("minDays").isNull(),
                    criteriaBuilder.lessThanOrEqualTo(configJoin.get("minDays"), days)
            );

            Predicate maxDays = criteriaBuilder.or(
                    configJoin.get("maxDays").isNull(),
                    criteriaBuilder.greaterThanOrEqualTo(configJoin.get("maxDays"), days)
            );

            return criteriaBuilder.and(minDays, maxDays);
        };
    }

    public static Specification<AvailabilityPeriod> hasDate(LocalDate date) {
        return (root, query, criteriaBuilder) -> {
            var dateSubquery = query.subquery(Integer.class);
            var dateRoot = dateSubquery.from(AvailabilityDate.class);
            dateSubquery.select(criteriaBuilder.literal(1))
                    .where(criteriaBuilder.equal(dateRoot.get("date"), date));

            return criteriaBuilder.exists(dateSubquery);
        };
    }

    public static Specification<AvailabilityPeriod> available(List<LocalDate> days) {
        return (root, query, builder) -> {
            query.distinct(true);

            // Filter days
            List<Predicate> hasAnyDatesPredicates = new ArrayList<>();
            List<Predicate> noBookingsForDatesPredicates = new ArrayList<>();
            for ( LocalDate date : days) {

                // Find if period has date
                var periodHasDate = AvailabilityPeriodSpecification.hasDate(date).toPredicate(root, query, builder);

                // Find if active bookings exists for day
                Subquery<Integer> bookingSubquery = query.subquery(Integer.class);
                Root<Order> bookingRoot = bookingSubquery.from(Order.class);
                bookingSubquery.select(builder.literal(1));
                bookingSubquery.where(
                    BookingSpecification.hasBookingForDate(date, root.get("availability").get("account").get("id"))
                        .toPredicate(bookingRoot, query, builder)
                );
                var periodNoBookings = builder.not(builder.exists(bookingSubquery));

                hasAnyDatesPredicates.add(periodHasDate);
                noBookingsForDatesPredicates.add(periodNoBookings);
            }

            return builder.and(
                    AvailabilityPeriodSpecification.isAvailable().toPredicate(root, query, builder),
                    builder.and(noBookingsForDatesPredicates.toArray(Predicate[]::new)),
                    builder.or(hasAnyDatesPredicates.toArray(Predicate[]::new))
            );
        };
    }
}
