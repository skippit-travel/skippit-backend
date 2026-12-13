package com.skippit.booking;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.product.QProduct;

public class BookingPredicates {
    private BookingPredicates() {}

    public static BooleanExpression holds(QBooking booking) {
        return booking.status.eq(Status.ACTIVE).and(booking.bookStatus.in(BookStatus.APPROVAL_PENDING, BookStatus.APPROVED));
    }

    public static BooleanExpression hasNoBookingDuring(QProduct product, Trip trip) {
        QBooking booking = new QBooking("tripBooking");
        return JPAExpressions.selectOne().from(booking)
                .where(holds(booking), booking.product.id.eq(product.id), booking.from.lt(trip.checkout()), booking.to.gt(trip.from()))
                .notExists();
    }
}
