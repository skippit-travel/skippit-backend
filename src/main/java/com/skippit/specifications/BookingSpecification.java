package com.skippit.specifications;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.model.base.Status;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.book.QBooking;
import com.skippit.model.product.QProduct;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;

public class BookingSpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private BookingSpecification() {}

    public static Specification<Booking> hasBookingForDate(LocalDate date, Path<Long> crewPath) {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("product").get("id"), crewPath),
            builder.equal(root.get("status"), Status.ACTIVE),
            builder.or(
                builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING),
                builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
            ),
            builder.lessThanOrEqualTo(root.get("from"), date),
            builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }

    public static Specification<Booking> hasBookingForDate(Path<LocalDate> date, Path<Long> crewPath) {
        return (root, query, builder) -> builder.and(
            builder.equal(root.get("product").get("id"), crewPath),
            builder.equal(root.get("status"), Status.ACTIVE),
            builder.or(
                builder.equal(root.get("bookStatus"), BookStatus.APPROVAL_PENDING),
                builder.equal(root.get("bookStatus"), BookStatus.APPROVED)
            ),
            builder.lessThanOrEqualTo(root.get("from"), date),
            builder.greaterThanOrEqualTo(root.get("to"), date)
        );
    }

    public static BooleanBuilder hasBookingForDate(QBooking booking, QProduct product, LocalDate date) {
        return new BooleanBuilder()
            .and(booking.product.id.eq(product.id))
            .and(booking.status.eq(Status.ACTIVE))
            .and(
                new BooleanBuilder()
                    .or(booking.bookStatus.eq(BookStatus.APPROVAL_PENDING))
                    .or(booking.bookStatus.eq(BookStatus.APPROVED))
            )
            .and(booking.from.loe(date))
            .and(booking.to.goe(date));
    }

    public static BooleanExpression hasNotBookingForDate(QProduct product, LocalDate date) {
        QBooking bookingSub = QBooking.booking;
        return JPAExpressions.selectFrom(bookingSub)
                .where(BookingSpecification.hasBookingForDate(bookingSub, product, date))
                .notExists();
    }

    public static BooleanBuilder hasNotBookingForDates(QProduct product, List<LocalDate> days) {
        BooleanBuilder overallPredicate = new BooleanBuilder();
        for (LocalDate date: days) {
            overallPredicate.and(BookingSpecification.hasNotBookingForDate(product, date));
        }
        return overallPredicate;
    }
}
