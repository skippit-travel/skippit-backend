package com.skippit.search;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityDateSpecification;
import com.skippit.availability.AvailabilitySpecification;
import com.skippit.location.Area;
import com.skippit.location.AreaGroup;
import com.skippit.product.Product;
import com.skippit.reference.Language;
import com.skippit.reference.LicenceType;
import com.skippit.skipper.CrewType;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SearchProductSpecs {
    private SearchProductSpecs() {}

    public static <T extends Product> Specification<T> id(Long id) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("id"), id);
        };
    }

    public static <T extends Product> Specification<T> user(Long userId) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("user").get("id"), userId);
        };
    }

    public static Specification<Product> hasTypes(List<CrewType> types) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Product, CrewType> join = root.join("types", JoinType.LEFT);
            return join.in(types);
        };
    }

    public static Specification<Product> hasLicenceTypes(List<LicenceType> licenceTypes) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Product, LicenceType> join = root.join("licenceTypes", JoinType.LEFT);
            return join.in(licenceTypes);
        };
    }

    public static Specification<Product> speaks(List<String> langs) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Product, Language> join = root.join("languages", JoinType.LEFT);
            return join.<String>get("code").in(langs);
        };
    }

    public static Specification<Product> worksInAreaGroup(List<String> areas) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Product, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
            return areaGroupsJoin.<String>get("code").in(areas);
        };
    }

    public static Specification<Product> worksInArea(List<String> areas) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Product, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
            Join<Product, Area> areasJoin = areaGroupsJoin.join("areas", JoinType.LEFT);
            return areasJoin.<String>get("code").in(areas);
        };
    }

    public static <T extends Product> Specification<T> validateMinMaxDays(Integer daysCount) {
        return (root, query, builder) -> AvailabilitySpecification
                .validateMinMaxDays(root.get("availability"), daysCount)
                .toPredicate(query.from(Availability.class), query, builder);
    }

    public static <T extends Product> Specification<T> isAvailableForDates(List<LocalDate> days, Integer priceFrom, Integer priceTo) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (LocalDate date : days) {
                query.distinct(true);
                var dateSubquery = query.subquery(Integer.class);
                var dateRoot = dateSubquery.from(AvailabilityDate.class);

                List<Predicate> amountPredicates = new ArrayList<>();
                amountPredicates.add(builder.greaterThanOrEqualTo(dateRoot.get("amount"), Objects.requireNonNullElse(priceFrom, 0)));
                if (priceTo != null) amountPredicates.add(builder.lessThanOrEqualTo(dateRoot.get("amount"), priceTo));

                dateSubquery.select(builder.literal(1));
                dateSubquery.where(
                    builder.equal(dateRoot.get("availability").get("product").get("id"), root.get("id")),
                    builder.equal(dateRoot.get("date"), date),
                    builder.and(amountPredicates.toArray(Predicate[]::new))
                );
                predicates.add(builder.exists(dateSubquery));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static <T extends Product> Specification<T> hasNotBookingForDates(List<LocalDate> days) {
        return (root, query, builder) -> {
            Path<Long> productIdPath = root.get("availability").get("product").get("id");
            List<Predicate> predicates = new ArrayList<>();
            for ( LocalDate date : days) {
                Subquery<Integer> bookingSubquery = AvailabilityDateSpecification.getBookingSubqueryForDate(productIdPath, query, builder, date);
                predicates.add(builder.not(builder.exists(bookingSubquery)));
                predicates.add(AvailabilityDateSpecification.isNotReserved(productIdPath, query, builder, builder.literal(date)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
