package com.skippit.availability;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.product.QProduct;

import java.time.LocalDate;

public class ExternalReservationPredicates {
    private ExternalReservationPredicates() {}

    public static BooleanExpression isNotReservedOn(QProduct product, LocalDate date) {
        QExternalReservation reservation = QExternalReservation.externalReservation;
        return JPAExpressions.selectFrom(reservation)
                .where(
                    reservation.product.id.eq(product.id),
                    reservation.from.loe(date),
                    reservation.to.gt(date)
                )
                .notExists();
    }
}
