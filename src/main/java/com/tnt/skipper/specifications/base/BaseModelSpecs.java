package com.tnt.skipper.specifications.base;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author TnT
 *
 */
public class BaseModelSpecs {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private BaseModelSpecs() {}

	public static <T extends BaseModel> Specification<T> isActive() {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.ACTIVE);
	}
	public static <T extends BaseModel> Specification<T> withId(Long id) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), id);
	}
}
