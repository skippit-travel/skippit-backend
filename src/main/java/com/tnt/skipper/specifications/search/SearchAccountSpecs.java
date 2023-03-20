package com.tnt.skipper.specifications.search;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.qualification.LicenceType;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.*;
import java.time.LocalDate;
import java.util.ArrayList;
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

	public static Specification<Account> hasLicenceTypes(LicenceType licenceType) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<Account, LicenceType> join = root.join("licenceTypes", JoinType.LEFT);
			return criteriaBuilder.equal(join, licenceType);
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

	public static Specification<Account> daysRange(Integer days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);

			Join<Account, AvailabilityConfig> configJoin = root.join("availabilityConfig", JoinType.LEFT);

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

	public static Specification<Account> available(List<LocalDate> days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);

			List<Predicate> daysPreds = new ArrayList<>();
			for ( LocalDate day : days) {
				daysPreds.add(getDateSub(query, criteriaBuilder, root, day));
			}

			return criteriaBuilder.and(daysPreds.toArray(new Predicate[] {}));
		};
	}

	private static Predicate getDateSub(
			CriteriaQuery<?> query,
			CriteriaBuilder criteriaBuilder,
			Root<Account> root,
			LocalDate date) {

		Subquery<Long> bookSub = query.subquery(Long.class);
		Root<Order> bookRoot = bookSub.from(Order.class);
		bookSub.select(bookRoot.get("id"));
		bookSub.where(
				criteriaBuilder.equal(bookRoot.get("account"), root.get("id")),
				criteriaBuilder.lessThanOrEqualTo(bookRoot.get("from"), date),
				criteriaBuilder.greaterThanOrEqualTo(bookRoot.get("to"), date)
		);

		Subquery<Long> sub = query.subquery(Long.class);
		Root<AvailabilityItem> subRoot = sub.from(AvailabilityItem.class);
		sub.select(subRoot.get("id"));
		sub.where(
				criteriaBuilder.equal(root.get("id"), subRoot.get("availability").get("availabilityConfig").get("account").get("id")),
				criteriaBuilder.equal(subRoot.get("status"), Status.AVAILABLE),
				criteriaBuilder.equal(subRoot.get("date"), date)
		);

		return criteriaBuilder.and(
				criteriaBuilder.isNull(bookSub),
				criteriaBuilder.exists(sub)
		);
	}
}
