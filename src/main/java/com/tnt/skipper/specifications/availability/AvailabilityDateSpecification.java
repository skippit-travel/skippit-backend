package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.specifications.BookingSpecification;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityDateSpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private AvailabilityDateSpecification() {}

    public static Specification<AvailabilityDate> forCrew(Long crew) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("availability").get("crew").get("id"), crew);
    }

    public static Specification<AvailabilityDate> validateMinMaxDays(Integer days) {
        return (root, query, criteriaBuilder) -> AvailabilitySpecification
                .validateMinMaxDays(root.get("availability"), days)
                .toPredicate(query.from(Availability.class), query, criteriaBuilder);
    }

    public static Specification<AvailabilityDate> available(Long crew) {
        return (root, query, builder) -> {
            var bookingSubquery = query.subquery(Integer.class);
            var bookingRoot = bookingSubquery.from(Booking.class);
            bookingSubquery.where(
                BookingSpecification
                    .hasBookingForDate(root.get("date"), root.get("availability").get("crew").get("id"))
                    .toPredicate(bookingRoot, query, builder)
            );
            return builder.and(
                builder.equal(root.get("availability").get("crew").get("id"), crew),
                builder.not(builder.exists(bookingSubquery))
            );
        };
    }

    public static Specification<AvailabilityDate> isAvailableForDates(List<LocalDate> days) {
        return (root, query, builder) -> root.get("date").in(days);
    }

    /**
     * Find if active bookings exist for each day
     *
     * @param days List<LocalDate>
     * @return Specification<AvailabilityDate>
     */
    public static Specification<AvailabilityDate> hasNotBookingForDates(List<LocalDate> days) {
        return (root, query, builder) -> {
            Path<Long> crewIdPath = root.get("availability").get("crew").get("id");
            List<Predicate> predicates = new ArrayList<>();
            for ( LocalDate date : days) {
                Subquery<Integer> bookingSubquery = AvailabilityDateSpecification.getBookingSubqueryForDate(crewIdPath, query, builder, date);
                predicates.add(builder.not(builder.exists(bookingSubquery)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Subquery<Integer> getBookingSubqueryForDate(Path<Long> crewIdPath, CriteriaQuery<?> query, CriteriaBuilder builder, LocalDate date) {
        Subquery<Integer> bookingSubquery = query.subquery(Integer.class);
        Root<Booking> bookingRoot = bookingSubquery.from(Booking.class);
        bookingSubquery.select(builder.literal(1));
        bookingSubquery.where(
                BookingSpecification
                        .hasBookingForDate(date, crewIdPath)
                        .toPredicate(bookingRoot, query, builder)
        );
        return bookingSubquery;
    }
}
