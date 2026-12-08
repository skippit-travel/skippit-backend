package com.skippit.specifications.base;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Status;
import org.springframework.data.jpa.domain.Specification;

public class BaseModelSpecs {
    private BaseModelSpecs() {}

    public static <T extends BaseModel> Specification<T> isActive() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.ACTIVE);
    }
    public static <T extends BaseModel> Specification<T> withId(Long id) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), id);
    }
}
