package com.tnt.skipper.specifications.search;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.AccountType;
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
public class SearchAccountSpecs {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private SearchAccountSpecs() {}

    public static Specification<Account> id(Long id) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("id"), id);
        };
    }

	public static Specification<Account> hasTypes(List<AccountType> types) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, AccountType> join = root.join("types", JoinType.LEFT);
			return join.in(types);
		};
	}

	public static Specification<Account> hasLicenceTypes(List<LicenceType> licenceTypes) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, LicenceType> join = root.join("licenceTypes", JoinType.LEFT);
			return join.in(licenceTypes);
		};
	}

	public static Specification<Account> speaks(List<String> langs) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, Language> join = root.join("languages", JoinType.LEFT);
			return join.<String>get("code").in(langs);
		};
	}

	public static Specification<Account> worksInAreaGroup(List<String> areas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
			return areaGroupsJoin.<String>get("code").in(areas);
		};
	}

	public static Specification<Account> worksInArea(List<String> areas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
			Join<Account, Area> areasJoin = areaGroupsJoin.join("areas", JoinType.LEFT);
			return areasJoin.<String>get("code").in(areas);
		};
	}

	public static Specification<Account> validateMinMaxDays(Integer days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
            var periodSubquery = query.subquery(Integer.class);
            var periodRoot = periodSubquery.from(AvailabilityPeriod.class);
            periodSubquery.select(criteriaBuilder.literal(1));
            periodSubquery.where(
                    criteriaBuilder.equal(periodRoot.get("availability").get("account").get("id"), root.get("id")),
                    AvailabilityPeriodSpecification.validateMinMaxDays(days).toPredicate(periodRoot, query, criteriaBuilder)
            );
            return criteriaBuilder.exists(periodSubquery);
		};
	}

	public static Specification<Account> available(List<LocalDate> days) {
		return (root, query, builder) -> {
			query.distinct(true);
            var periodSubquery = query.subquery(Integer.class);
            var periodRoot = periodSubquery.from(AvailabilityPeriod.class);
            periodSubquery.select(builder.literal(1));
            periodSubquery.where(
                    builder.equal(periodRoot.get("availability").get("account").get("id"), root.get("id")),
                    AvailabilityPeriodSpecification.available(days).toPredicate(periodRoot, query, builder)
            );
            return builder.exists(periodSubquery);
		};
	}
}
