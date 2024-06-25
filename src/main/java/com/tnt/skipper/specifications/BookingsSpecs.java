package com.tnt.skipper.specifications;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.book.BookStatus;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.product.crew.Crew;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookingsSpecs {

    /**
     * Private constructor to hide the public implicit one
     */
    private BookingsSpecs() {}

    public static <T extends BaseModel> Specification<T> forCrew(Long id) {
        return (root, query, criteriaBuilder) -> {
            Join<Booking, Crew> join = root.join("crew", JoinType.LEFT);
            return criteriaBuilder.equal(join.get("id"), id);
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
            builder.lessThanOrEqualTo(root.get("from"), now),
            builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
        );
    }
}
