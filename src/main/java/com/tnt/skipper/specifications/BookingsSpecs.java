package com.tnt.skipper.specifications;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.product.crew.Crew;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class BookingsSpecs {
    public static <T extends BaseModel> Specification<T> forCrew(Long id) {
        return (root, query, criteriaBuilder) -> {
            Join<Order, Crew> join = root.join("crew", JoinType.LEFT);
            return criteriaBuilder.equal(join.get("id"), id);
        };
    }
    public static <T extends BaseModel> Specification<T> pendingApproval() {
        return (root, query, builder) -> builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING);
    }
    public static <T extends BaseModel> Specification<T> current() {
        return (root, query, builder) -> {
            var date = java.time.LocalDate.now();
            return builder.and(
                builder.greaterThanOrEqualTo(root.get("from"), date),
                builder.lessThanOrEqualTo(root.get("to"), date)
            );
        };
    }
    public static <T extends BaseModel> Specification<T> upcoming() {
        return (root, query, builder) -> {
            var date = java.time.LocalDate.now();
            return builder.and(
                builder.lessThanOrEqualTo(root.get("from"), date),
                builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
            );
        };
    }
}
