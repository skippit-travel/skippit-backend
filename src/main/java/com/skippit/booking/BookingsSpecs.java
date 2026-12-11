package com.skippit.booking;

import com.skippit.common.BaseModel;
import com.skippit.product.Product;
import com.skippit.user.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookingsSpecs {
    private BookingsSpecs() {}

    public static <T extends BaseModel> Specification<T> forProductUser(Long id) {
        return (root, query, criteriaBuilder) -> {
            Join<Booking, Product> joinSkipper = root.join("product", JoinType.INNER);
            Join<Product, User> joinUser = joinSkipper.join("user", JoinType.INNER);
            return criteriaBuilder.equal(joinUser.get("id"), id);
        };
    }
    public static <T extends BaseModel> Specification<T> pendingApproval(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.greaterThanOrEqualTo(root.get("from"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING),
            builder.or(builder.isNull(root.get("requireApproval")), builder.isTrue(root.get("requireApproval")))
        );
    }
    public static <T extends BaseModel> Specification<T> current(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.lessThanOrEqualTo(root.get("from"), now),
            builder.greaterThan(root.get("to"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
        );
    }
    public static <T extends BaseModel> Specification<T> upcoming(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.greaterThan(root.get("from"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
        );
    }
}
