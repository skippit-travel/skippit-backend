package com.tnt.skipper.specifications.base;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.account.business.BusinessAccount;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author TnT
 *
 */
public class BaseModelSpecs {
	public static Specification<BusinessAccount> isActive() {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.ACTIVE);
	}
	public static Specification<BusinessAccount> withId(Long id) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), id);
	}
}
