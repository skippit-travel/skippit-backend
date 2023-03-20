package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvailabilitySpec {

    /**
     * Private constructor to hide the public implicit one
     */
    private AvailabilitySpec() {}

    public static Specification<Availability> isAvailable() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), Status.AVAILABLE);
    }

    public static Specification<Availability> forAccount(Long account) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("availabilityConfig").get("account").get("id"), account);
    }

    public static Specification<Availability> daysRange(Integer days) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);

            Join<Availability, AvailabilityConfig> configJoin = root.join("availabilityConfig", JoinType.LEFT);

            Predicate minDays = criteriaBuilder.or(
                    configJoin.get("minDays").isNull(),
                    criteriaBuilder.lessThanOrEqualTo(configJoin.get("minDays"), days)
            );

            Predicate maxDays = criteriaBuilder.or(
                    configJoin.get("maxDays").isNull(),
                    criteriaBuilder.greaterThanOrEqualTo(configJoin.get("maxDays"), days)
            );

            return criteriaBuilder.and(minDays, maxDays);
        };
    }

    public static Specification<Availability> available(List<LocalDate> days) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);

            // Join with Order table
            Join<Availability, AvailabilityConfig> configJoin = root.join("availabilityConfig", JoinType.LEFT);
            Join<AvailabilityConfig, Account> accountJoin = configJoin.join("account", JoinType.LEFT);

            // Filter days
            List<Predicate> preds = new ArrayList<>();
            for ( LocalDate day : days) {

                // Find if active books exists for day
                Subquery<Long> bookSub = query.subquery(Long.class);
                Root<Order> bookRoot = bookSub.from(Order.class);
                bookSub.select(bookRoot.get("id"));
                bookSub.where(
                        criteriaBuilder.equal(bookRoot.get("account").get("id"), accountJoin.get("id")),
                        criteriaBuilder.equal(bookRoot.get("status"), Status.ACTIVE),
                        criteriaBuilder.notEqual(bookRoot.get("bookStatus"), BookStatus.CANCELED),
                        criteriaBuilder.lessThanOrEqualTo(bookRoot.get("from"), day),
                        criteriaBuilder.greaterThanOrEqualTo(bookRoot.get("to"), day)
                );

                // Find if items exist for day
                Subquery<Long> itemSub = query.subquery(Long.class);
                Root<AvailabilityItem> itemRoot = itemSub.from(AvailabilityItem.class);
                itemSub.select(itemRoot.get("id"));
                itemSub.where(
                        criteriaBuilder.equal(itemRoot.get("availability").get("id"), root.get("id")),
                        criteriaBuilder.equal(itemRoot.get("status"), Status.AVAILABLE),
                        criteriaBuilder.equal(itemRoot.get("date"), day)
                );

                preds.add(
                        criteriaBuilder.and(
                                criteriaBuilder.isNull(bookSub),
                                criteriaBuilder.exists(itemSub)
                        )
                );
            }

            return criteriaBuilder.and(preds.toArray(new Predicate[] {}));
        };
    }
}
