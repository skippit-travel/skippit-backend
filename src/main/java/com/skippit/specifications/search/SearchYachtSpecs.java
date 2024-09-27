package com.skippit.specifications.search;

import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.specifications.availability.AvailabilityDateSpecification;
import com.skippit.specifications.availability.AvailabilitySpecification;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SearchYachtSpecs {

    /**
     * Private constructor to hide the public implicit one
     */
    private SearchYachtSpecs() {}

    public static Specification<Yacht> validateMinMaxDays(Integer daysCount) {
        return (root, query, builder) -> AvailabilitySpecification
                .validateMinMaxDays(root.get("availability"), daysCount)
                .toPredicate(query.from(Availability.class), query, builder);
    }

    public static Specification<Yacht> isAvailableForDates(List<LocalDate> days) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (LocalDate date : days) {
                query.distinct(true);
                var dateSubquery = query.subquery(Integer.class);
                var dateRoot = dateSubquery.from(AvailabilityDate.class);
                dateSubquery.select(builder.literal(1));
                dateSubquery.where(
                        builder.equal(dateRoot.get("availability").get("product").get("id"), root.get("id")),
                        builder.equal(dateRoot.get("date"), date),
                        builder.greaterThan(dateRoot.get("amount"), 0)
                );
                predicates.add(builder.exists(dateSubquery));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Specification<Yacht> hasNotBookingForDates(List<LocalDate> days) {
        return (root, query, builder) -> {
            Path<Long> productIdPath = root.get("availability").get("product").get("id");
            List<Predicate> predicates = new ArrayList<>();
            for ( LocalDate date : days) {
                Subquery<Integer> bookingSubquery = AvailabilityDateSpecification.getBookingSubqueryForDate(productIdPath, query, builder, date);
                predicates.add(builder.not(builder.exists(bookingSubquery)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
