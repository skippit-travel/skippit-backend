package com.skippit.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.model.base.Status;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.QBooking;
import com.skippit.model.product.QProduct;

import java.time.LocalDate;
import java.util.List;

public class BookingPredicates {
    private BookingPredicates() {}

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
                .where(BookingPredicates.hasBookingForDate(bookingSub, product, date))
                .notExists();
    }

    public static BooleanBuilder hasNotBookingForDates(QProduct product, List<LocalDate> days) {
        BooleanBuilder overallPredicate = new BooleanBuilder();
        for (LocalDate date: days) {
            overallPredicate.and(BookingPredicates.hasNotBookingForDate(product, date));
        }
        return overallPredicate;
    }
}
