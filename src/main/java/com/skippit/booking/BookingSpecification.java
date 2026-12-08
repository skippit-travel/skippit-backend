package com.skippit.booking;

import com.skippit.common.Status;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookingSpecification {
    private BookingSpecification() {}

    public static Specification<Booking> hasBookingForDate(LocalDate date, Path<Long> skipperPath) {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("product").get("id"), skipperPath),
            builder.equal(root.get("status"), Status.ACTIVE),
            builder.or(
                builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING),
                builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
            ),
            builder.lessThanOrEqualTo(root.get("from"), date),
            builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }

    public static Specification<Booking> hasBookingForDate(Path<LocalDate> date, Path<Long> skipperPath) {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("product").get("id"), skipperPath),
            builder.equal(root.get("status"), Status.ACTIVE),
            builder.or(
                builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING),
                builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
            ),
            builder.lessThanOrEqualTo(root.get("from"), date),
            builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }
}
