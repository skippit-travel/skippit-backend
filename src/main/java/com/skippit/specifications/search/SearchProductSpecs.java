package com.skippit.specifications.search;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.model.area.Area;
import com.skippit.model.area.AreaGroup;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.language.Language;
import com.skippit.model.product.Product;
import com.skippit.model.product.QProduct;
import com.skippit.model.product.crew.CrewType;
import com.skippit.model.qualification.LicenceType;
import com.skippit.specifications.availability.AvailabilityDateSpecification;
import com.skippit.specifications.availability.AvailabilitySpecification;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author TnT
 *
 */
public class SearchProductSpecs {

	/**
	 * Private constructor to hide the public implicit one
	 */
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

    /**
     * Find if availability_date exist for each date
     *
     * @param days List<LocalDate>
     * @return Specification<Product>
     */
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

    public static BooleanExpression isAvailableForDates(QProduct product, List<LocalDate> days, Integer priceFrom, Integer priceTo) {
        QAvailabilityDate dateRoot = QAvailabilityDate.availabilityDate; // QueryDSL metamodel for AvailabilityDate

        BooleanExpression overallPredicate = null;

        for (LocalDate date : days) {
            // Base subquery
            BooleanExpression amountPredicate = dateRoot.amount.goe(Objects.requireNonNullElse(priceFrom, 0)); // amount >= priceFrom
            if (priceTo != null) {
                amountPredicate = amountPredicate.and(dateRoot.amount.loe(priceTo)); // amount <= priceTo
            }

            // Subquery: Check for the existence of availability date for the given product and date
            BooleanExpression dateSubquery = JPAExpressions.selectOne()
                    .from(dateRoot)
                    .where(
                            dateRoot.availability.product.id.eq(product.id), // Match product id
                            dateRoot.date.eq(date), // Match the specific date
                            amountPredicate // Apply amount filters
                    )
                    .exists(); // Exists clause

            // Combine subqueries for all dates
            overallPredicate = (overallPredicate == null) ? dateSubquery : overallPredicate.and(dateSubquery);
        }

        return overallPredicate; // Combine all date predicates (AND)
    }

    /**
     * Find if active bookings exist for each day
     *
     * @param days List<LocalDate>
     * @return Specification<Product>
     */
    public static <T extends Product> Specification<T> hasNotBookingForDates(List<LocalDate> days) {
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
