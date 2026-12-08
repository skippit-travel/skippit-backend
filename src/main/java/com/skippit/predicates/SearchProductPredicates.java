package com.skippit.predicates;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.product.QProduct;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class SearchProductPredicates {
    private SearchProductPredicates() {}

    public static BooleanExpression isAvailableForDates(QProduct product, List<LocalDate> days, Integer priceFrom, Integer priceTo) {
        QAvailabilityDate dateRoot = QAvailabilityDate.availabilityDate;

        BooleanExpression overallPredicate = null;

        for (LocalDate date : days) {
            BooleanExpression amountPredicate = dateRoot.amount.goe(Objects.requireNonNullElse(priceFrom, 0));
            if (priceTo != null) {
                amountPredicate = amountPredicate.and(dateRoot.amount.loe(priceTo));
            }

            BooleanExpression dateSubquery = JPAExpressions.selectOne()
                    .from(dateRoot)
                    .where(
                            dateRoot.availability.product.id.eq(product.id),
                            dateRoot.date.eq(date),
                            amountPredicate
                    )
                    .exists();

            overallPredicate = (overallPredicate == null) ? dateSubquery : overallPredicate.and(dateSubquery);
        }

        return overallPredicate;
    }
}
