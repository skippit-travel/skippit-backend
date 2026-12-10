package com.skippit.search;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.SubQueryExpression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.QAvailabilityDate;
import com.skippit.product.QProduct;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SearchProductPredicates {
    private SearchProductPredicates() {}

    public static BooleanExpression isAvailableForDates(QProduct product, List<LocalDate> days, Integer priceFrom, Integer priceTo) {
        QAvailabilityDate dateRoot = QAvailabilityDate.availabilityDate;

        BooleanExpression overallPredicate = null;

        for (LocalDate date : days) {
            BooleanExpression amountPredicate = AvailabilityDate.finalAmount(dateRoot).goe(Objects.requireNonNullElse(priceFrom, 0));
            if (priceTo != null) {
                amountPredicate = amountPredicate.and(AvailabilityDate.finalAmount(dateRoot).loe(priceTo));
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

    public static OrderSpecifier<?>[] orderBy(QProduct product, String[] sortArray, List<LocalDate> days) {
        List<OrderSpecifier<?>> orderSpecifiers = new ArrayList<>();
        for (String sort : sortArray) {
            String[] parts = sort.split(":");
            if (parts.length == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            String property = parts[0].trim();
            Order direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("ASC") ? Order.ASC : Order.DESC;

            if (property.equals("insertedAt")) {
                orderSpecifiers.add(new OrderSpecifier<>(direction, product.insertedAt));
            }
            else if (property.equals("price")) {
                QAvailabilityDate qAvailabilityDate = QAvailabilityDate.availabilityDate;

                BooleanBuilder wherePredicates = new BooleanBuilder();
                wherePredicates.and(qAvailabilityDate.availability.product.id.eq(product.id));
                wherePredicates.and(
                    days.stream()
                        .map(qAvailabilityDate.date::eq)
                        .reduce(new BooleanBuilder(), BooleanBuilder::or, BooleanBuilder::or)
                );

                SubQueryExpression<Integer> totalPriceSubquery = JPAExpressions
                        .select(AvailabilityDate.finalAmount(qAvailabilityDate).sum())
                        .from(qAvailabilityDate)
                        .where(wherePredicates);

                orderSpecifiers.add(new OrderSpecifier<>(
                        direction,
                        Expressions.numberTemplate(Integer.class, "({0})", totalPriceSubquery),
                        OrderSpecifier.NullHandling.NullsLast
                ));
            }
        }
        return orderSpecifiers.toArray(new OrderSpecifier[0]);
    }

    public static <T> Page<T> fetchPage(EntityManager entityManager, EntityPathBase<T> root, Predicate predicate, OrderSpecifier<?>[] orderBy, Pageable pageable) {
        Long total = new JPAQuery<>(entityManager)
                .select(root.count())
                .from(root)
                .where(predicate)
                .fetchOne();

        List<T> content = new JPAQuery<>(entityManager)
                .select(root)
                .from(root)
                .where(predicate)
                .orderBy(orderBy)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        return new PageImpl<>(content, pageable, total);
    }
}
