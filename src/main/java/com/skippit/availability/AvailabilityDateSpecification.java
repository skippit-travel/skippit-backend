package com.skippit.availability;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingSpecification;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityDateSpecification {
    private AvailabilityDateSpecification() {}

    public static Specification<AvailabilityDate> forProduct(Long product) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("availability").get("product").get("id"), product);
    }

    public static Specification<AvailabilityDate> validateMinMaxDays(Integer days) {
        return (root, query, criteriaBuilder) -> AvailabilitySpecification
            .validateMinMaxDays(root.get("availability"), days)
            .toPredicate(query.from(Availability.class), query, criteriaBuilder);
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
                builder.not(builder.exists(bookingSubquery)),
                isNotReserved(root.get("availability").get("product").get("id"), query, builder, root.get("date"))
            );
        };
    }

    public static Specification<AvailabilityDate> isAvailableForDates(List<LocalDate> days) {
        return (root, query, builder) -> root.get("date").in(days);
    }

    public static Specification<AvailabilityDate> hasNotBookingForDates(List<LocalDate> days) {
        return (root, query, builder) -> {
            Path<Long> productIdPath = root.get("availability").get("product").get("id");
            List<Predicate> predicates = new ArrayList<>();
            for ( LocalDate date : days) {
                Subquery<Integer> bookingSubquery = AvailabilityDateSpecification.getBookingSubqueryForDate(productIdPath, query, builder, date);
                predicates.add(builder.not(builder.exists(bookingSubquery)));
                predicates.add(isNotReserved(productIdPath, query, builder, builder.literal(date)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Subquery<Integer> getBookingSubqueryForDate(Path<Long> productIdPath, CriteriaQuery<?> query, CriteriaBuilder builder, LocalDate date) {
        Subquery<Integer> bookingSubquery = query.subquery(Integer.class);
        Root<Booking> bookingRoot = bookingSubquery.from(Booking.class);
        bookingSubquery.select(builder.literal(1));
        bookingSubquery.where(
            BookingSpecification
                .hasBookingForDate(date, productIdPath)
                .toPredicate(bookingRoot, query, builder)
        );
        return bookingSubquery;
    }

    public static Predicate isNotReserved(Path<Long> productIdPath, CriteriaQuery<?> query, CriteriaBuilder builder, Expression<LocalDate> date) {
        Subquery<Integer> subquery = query.subquery(Integer.class);
        Root<ExternalReservation> reservation = subquery.from(ExternalReservation.class);
        subquery.select(builder.literal(1));
        subquery.where(
            builder.equal(reservation.get("product").get("id"), productIdPath),
            builder.lessThanOrEqualTo(reservation.get("from"), date),
            builder.greaterThan(reservation.get("to"), date)
        );
        return builder.not(builder.exists(subquery));
    }
}
