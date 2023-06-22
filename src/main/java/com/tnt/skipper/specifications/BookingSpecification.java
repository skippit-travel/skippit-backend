package com.tnt.skipper.specifications;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookingSpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private BookingSpecification() {}

    public static Specification<Order> hasBookingForDate(LocalDate date, Path<Long> accountPath) {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("account").get("id"), accountPath),
            builder.equal(root.get("status"), Status.ACTIVE),
            builder.or(
                    builder.equal(root.get("bookStatus"), BookStatus.PAYMENT_PENDING),
                    builder.equal(root.get("bookStatus"), BookStatus.PAYMENT_CONFIRMED)
            ),
            builder.lessThanOrEqualTo(root.get("from"), date),
            builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }

    public static Specification<Order> hasBookingForDate(Path<LocalDate> date, Path<Long> accountPath) {
        return (root, query, builder) -> builder.and(
                builder.equal(root.get("account").get("id"), accountPath),
                builder.equal(root.get("status"), Status.ACTIVE),
                builder.or(
                        builder.equal(root.get("bookStatus"), BookStatus.PAYMENT_PENDING),
                        builder.equal(root.get("bookStatus"), BookStatus.PAYMENT_CONFIRMED)
                ),
                builder.lessThanOrEqualTo(root.get("from"), date),
                builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }
}
