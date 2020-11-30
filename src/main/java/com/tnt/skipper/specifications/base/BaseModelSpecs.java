package com.tnt.skipper.specifications.base;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.account.business.Account;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author TnT
 *
 */
public class BaseModelSpecs {
	public static Specification<Account> isActive() {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.ACTIVE);
	}
	public static Specification<Account> withId(Long id) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), id);
	}
}
