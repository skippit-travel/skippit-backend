package com.tnt.skipper.specifications.search.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.location.WorkingArea;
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

	public static Specification<BusinessAccount> worksIn(List<String> workingAreas) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, WorkingArea> join = root.join("workingAreas", JoinType.LEFT);
			return join.<String>get("code").in(workingAreas);
		};
	}

	public static Specification<BusinessAccount> available(LocalDate date, Integer days) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);

			Integer daysCount = days != null ? days : 1;

			Join<BusinessAccount, AvailabilityConfig> config = root.join("availabilityConfig", JoinType.LEFT);
			Join<AvailabilityConfig, Availability> availabilities = config.join("availabilities", JoinType.LEFT);
			Join<Availability, AvailabilityItem> items = availabilities.join("items", JoinType.LEFT);

			List<Predicate> daysPreds = new ArrayList<>();
			daysPreds.add(getDateSub(query, criteriaBuilder, availabilities, date));
			for ( int i=1; i<=daysCount - 1; i++ ) {
				daysPreds.add(getDateSub(query, criteriaBuilder, availabilities, date.plusDays(i)));
			}

			return criteriaBuilder.and(daysPreds.toArray(new Predicate[] {}));
		};
	}

	private static Predicate getDateSub(
			CriteriaQuery query,
			CriteriaBuilder criteriaBuilder,
			Join<AvailabilityConfig, Availability> availabilities,
			LocalDate date) {

		Subquery<Long> sub = query.subquery(Long.class);
		Root<AvailabilityItem> subRoot = sub.from(AvailabilityItem.class);
		sub.select(subRoot.get("id"));
		sub.where(
				criteriaBuilder.equal(availabilities.get("id"), subRoot.get("availability").get("id")),
				criteriaBuilder.equal(subRoot.get("status"), Status.AVAILABLE),
				criteriaBuilder.equal(subRoot.get("date"), date)
		);
		return criteriaBuilder.exists(sub);
	}
}
