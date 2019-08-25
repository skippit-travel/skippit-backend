package com.tnt.skipper.specifications.search.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.tag.Character;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class SearchBusinessAccountSpecs {

    public static Specification<BusinessAccount> id(Long id) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("id"), id);
        };
    }

	public static Specification<BusinessAccount> hasTypes(List<BusinessAccountType> types) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, BusinessAccountTypeAssoc> join = root.join("typeAssocs", JoinType.LEFT);
			return join.<BusinessAccountType>get("type").in(types);
		};
	}

	public static Specification<BusinessAccount> speaks(List<String> langs) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, Language> join = root.join("languages", JoinType.LEFT);
			return join.<String>get("code").in(langs);
		};
	}

	public static Specification<BusinessAccount> withCharacters(List<String> characters) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, Character> join = root.join("characters", JoinType.LEFT);
			return join.<String>get("code").in(characters);
		};
	}

	public static Specification<BusinessAccount> worksIn(List<String> areas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
			Join<BusinessAccount, Area> areasJoin = areaGroupsJoin.join("areas", JoinType.LEFT);

			return areasJoin.<String>get("code").in(areas);
		};
	}

	public static Specification<BusinessAccount> daysRange(Integer days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);

			Join<BusinessAccount, AvailabilityConfig> configJoin = root.join("availabilityConfig", JoinType.LEFT);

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

	public static Specification<BusinessAccount> available(List<LocalDate> days) {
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
			CriteriaQuery query,
			CriteriaBuilder criteriaBuilder,
			Root<BusinessAccount> root,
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
