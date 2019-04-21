package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import java.time.LocalDate;

/**
 *
 * @author Tnt
 *
 */
public class AvailabilityItemSpec {

	public static Specification<AvailabilityItem> account(Long account) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Join<BusinessAccount, Availability> availabilityJoin = root.join("availability", JoinType.LEFT);
			Join<BusinessAccount, AvailabilityConfig> configJoin = availabilityJoin.join("availabilityConfig", JoinType.LEFT);
			Join<Availability, BusinessAccount> accountJoin = configJoin.join("account", JoinType.LEFT);
			return criteriaBuilder.equal(accountJoin.<Long>get("id"), account);
		};
	}

	public static Specification<AvailabilityItem> inDates(LocalDate from, LocalDate to) {
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			return criteriaBuilder.between(root.<LocalDate>get("date"), from, to);
		};
	}
}
