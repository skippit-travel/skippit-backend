package com.skippit.search;

import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.QAvailability;
import com.skippit.availability.QAvailabilityDate;
import com.skippit.booking.BookingPredicates;
import com.skippit.booking.QBooking;
import com.skippit.common.Trip;
import com.skippit.product.QProduct;

import java.time.LocalDate;

public class SearchProductPredicates {
    private SearchProductPredicates() {}

    public static BooleanExpression availableFor(QProduct product, Trip trip) {
        QAvailabilityDate night = new QAvailabilityDate("tripNight");
        QAvailability limits = new QAvailability("stayLimits");
        long nights = trip.nights();
        return JPAExpressions.select(night.date.countDistinct()).from(night)
                .where(night.availability.product.id.eq(product.id), night.date.goe(trip.from()), night.date.lt(trip.checkout()))
                .eq(nights)
                .and(JPAExpressions.selectOne().from(limits)
                        .where(limits.product.id.eq(product.id), limits.minDays.gt(nights).or(limits.maxDays.lt(nights)))
                        .notExists())
                .and(BookingPredicates.hasNoBookingDuring(product, trip));
    }

    public static Expression<Long> tripAmount(QProduct product, Trip trip) {
        QAvailabilityDate night = new QAvailabilityDate("pricedNight");
        return JPAExpressions.select(AvailabilityDate.finalAmount(night).sum()).from(night)
                .where(night.availability.product.id.eq(product.id), night.date.goe(trip.from()), night.date.lt(trip.checkout()));
    }

    public static Expression<Long> lowestFreePrice(QProduct product, LocalDate from) {
        QAvailabilityDate day = new QAvailabilityDate("freeDay");
        QBooking booking = new QBooking("dayBooking");
        return JPAExpressions.select(AvailabilityDate.finalAmount(day).min()).from(day)
                .where(
                        day.availability.product.id.eq(product.id),
                        day.date.goe(from),
                        JPAExpressions.selectOne().from(booking)
                                .where(BookingPredicates.holds(booking), booking.product.id.eq(product.id), booking.from.loe(day.date), booking.to.gt(day.date))
                                .notExists()
                );
    }
}
