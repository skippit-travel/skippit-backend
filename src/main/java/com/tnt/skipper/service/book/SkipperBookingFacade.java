package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.CreateSkipperBookingParams;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.service.availability.ProductAvailabilityFactory;
import com.tnt.skipper.service.availability.ProductAvailabilityService;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Service(SkipperBookingFacade.SPRING_KEY)
public class SkipperBookingFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookFacade";

    private final OrderService orderService;

    /**
     * Constructor
     *
     * @param orderService OrderService
     */
    public SkipperBookingFacade(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     *
     * @param account Account for which to check availability
     * @param dates List<LocalDate>
     * @return The eurocents for {@param account} in {@param from} {@param to}
     */
    public OfferDto getOffer(Long account, List<LocalDate> dates) {
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);
        List<AvailabilityPeriod> availabilities = availabilityService.check(account, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.calculate(availabilities, dates);
    }

    /**
     * Create and save a new booking
     *
     * @param authUser Logged in user
     * @param account Account to book
     * @param dates Dates to book
     * @return Order
     */
    public Order createBooking(AuthUser authUser, Long account, List<LocalDate> dates) {
        User user = TransformUser.authToUser(authUser);
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);

        List<AvailabilityPeriod> availabilities = availabilityService.check(account, dates);

        CreateSkipperBookingParams params = CreateSkipperBookingParams.builder()
                .account(account)
                .dates(dates)
                .availabilities(availabilities)
                .build();

        Order order = bookSkipperService.createBooking(user, params);
        if (order == null) return null;
        return orderService.save(order);
    }
}
