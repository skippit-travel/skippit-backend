package com.skippit.specifications;

import com.skippit.model.base.BaseModel;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.product.Product;
import com.skippit.model.user.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookingsSpecs {

    /**
     * Private constructor to hide the public implicit one
     */
    private BookingsSpecs() {}

    public static <T extends BaseModel> Specification<T> forProductUser(Long id) {
        return (root, query, criteriaBuilder) -> {
            Join<Booking, Product> joinCrew = root.join("product", JoinType.INNER);
            Join<Product, User> joinUser = joinCrew.join("user", JoinType.INNER);
            return criteriaBuilder.equal(joinUser.get("id"), id);
        };
    }
    public static <T extends BaseModel> Specification<T> pendingApproval(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.greaterThanOrEqualTo(root.get("from"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING)
        );
    }
    public static <T extends BaseModel> Specification<T> current(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.greaterThanOrEqualTo(root.get("from"), now),
            builder.lessThanOrEqualTo(root.get("to"), now)
        );
    }
    public static <T extends BaseModel> Specification<T> upcoming(LocalDate now) {
        return (root, query, builder) -> builder.and(
            builder.greaterThan(root.get("from"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
        );
    }
}
