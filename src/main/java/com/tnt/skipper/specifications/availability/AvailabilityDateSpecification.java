package com.tnt.skipper.specifications.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.specifications.BookingSpecification;
import org.springframework.data.jpa.domain.Specification;

public class AvailabilityDateSpecification {

    /**
     * Private constructor to hide the public implicit one
     */
    private AvailabilityDateSpecification() {}

    public static Specification<AvailabilityDate> available(Long crew) {
        return (root, query, builder) -> {
            var bookingSubquery = query.subquery(Integer.class);
            var bookingRoot = bookingSubquery.from(Order.class);
            bookingSubquery.where(
                BookingSpecification.hasBookingForDate(root.get("date"), root.get("availabilityPeriod").get("availability").get("crew").get("id"))
                    .toPredicate(bookingRoot, query, builder)
            );
            return builder.and(
                    builder.equal(root.get("availabilityPeriod").get("availability").get("crew").get("id"), crew),
                    builder.not(builder.exists(bookingSubquery))
            );
        };
    }
}
