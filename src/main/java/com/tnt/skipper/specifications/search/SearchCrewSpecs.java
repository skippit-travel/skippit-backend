package com.tnt.skipper.specifications.search;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.CrewType;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.specifications.availability.AvailabilityPeriodSpecification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class SearchCrewSpecs {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private SearchCrewSpecs() {}

    public static Specification<Crew> id(Long id) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("id"), id);
        };
    }

	public static Specification<Crew> hasTypes(List<CrewType> types) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Crew, CrewType> join = root.join("types", JoinType.LEFT);
			return join.in(types);
		};
	}

	public static Specification<Crew> hasLicenceTypes(List<LicenceType> licenceTypes) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Crew, LicenceType> join = root.join("licenceTypes", JoinType.LEFT);
			return join.in(licenceTypes);
		};
	}

	public static Specification<Crew> speaks(List<String> langs) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Crew, Language> join = root.join("languages", JoinType.LEFT);
			return join.<String>get("code").in(langs);
		};
	}

	public static Specification<Crew> worksInAreaGroup(List<String> areas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Crew, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
			return areaGroupsJoin.<String>get("code").in(areas);
		};
	}

	public static Specification<Crew> worksInArea(List<String> areas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Crew, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
			Join<Crew, Area> areasJoin = areaGroupsJoin.join("areas", JoinType.LEFT);
			return areasJoin.<String>get("code").in(areas);
		};
	}

	public static Specification<Crew> validateMinMaxDays(Integer days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
            var periodSubquery = query.subquery(Integer.class);
            var periodRoot = periodSubquery.from(AvailabilityPeriod.class);
            periodSubquery.select(criteriaBuilder.literal(1));
            periodSubquery.where(
                    criteriaBuilder.equal(periodRoot.get("availability").get("crew").get("id"), root.get("id")),
                    AvailabilityPeriodSpecification.validateMinMaxDays(days).toPredicate(periodRoot, query, criteriaBuilder)
            );
            return criteriaBuilder.exists(periodSubquery);
		};
	}

	public static Specification<Crew> available(List<LocalDate> days) {
		return (root, query, builder) -> {
			query.distinct(true);
            var periodSubquery = query.subquery(Integer.class);
            var periodRoot = periodSubquery.from(AvailabilityPeriod.class);
            periodSubquery.select(builder.literal(1));
            periodSubquery.where(
                    builder.equal(periodRoot.get("availability").get("crew").get("id"), root.get("id")),
                    AvailabilityPeriodSpecification.available(days).toPredicate(periodRoot, query, builder)
            );
            return builder.exists(periodSubquery);
		};
	}
}
