package com.tnt.skipper.specifications.search.account.business;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.location.WorkingArea;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import java.time.LocalDate;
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

	public static Specification<BusinessAccount> available(LocalDate date) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, AvailabilityConfig> config = root.join("availabilityConfig", JoinType.LEFT);
			Join<BusinessAccount, Availability> availabilities = config.join("availabilities", JoinType.LEFT);
			Join<Availability, AvailabilityItem> items = availabilities.join("items", JoinType.LEFT);

			return criteriaBuilder.and(
					criteriaBuilder.equal(items.get("date"), date),
					criteriaBuilder.equal(items.get("status"), Status.AVAILABLE)
			);
		};
	}
}
