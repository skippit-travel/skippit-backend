package com.skippit.availability;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingSpecification;
import com.skippit.common.Trip;
import org.springframework.data.jpa.domain.Specification;

public class AvailabilityDateSpecification {
    private AvailabilityDateSpecification() {}

    public static Specification<AvailabilityDate> forProduct(Long product) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("availability").get("product").get("id"), product);
    }

    public static Specification<AvailabilityDate> available(Long product) {
        return (root, query, builder) -> {
            var bookingSubquery = query.subquery(Integer.class);
            var bookingRoot = bookingSubquery.from(Booking.class);
            bookingSubquery.where(
                BookingSpecification
                    .hasBookingForDate(root.get("date"), root.get("availability").get("product").get("id"))
                    .toPredicate(bookingRoot, query, builder)
            );
            return builder.and(
                builder.equal(root.get("availability").get("product").get("id"), product),
                builder.not(builder.exists(bookingSubquery))
            );
        };
    }

    public static Specification<AvailabilityDate> within(Trip trip) {
        return (root, query, builder) -> builder.and(
                builder.greaterThanOrEqualTo(root.get("date"), trip.from()),
                builder.lessThan(root.get("date"), trip.checkout())
        );
    }
}
