package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.CreateCrewBookingParams;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityDate;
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
@Service(CrewBookingFacade.SPRING_KEY)
public class CrewBookingFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CrewBookingFacade";

    private final OrderService orderService;

    /**
     * Constructor
     *
     * @param orderService OrderService
     */
    public CrewBookingFacade(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     *
     * @param crew Crew for which to check availability
     * @param dates List<LocalDate>
     * @return The eurocents for {@param crew} in {@param from} {@param to}
     */
    public OfferDto getOffer(Long crew, List<LocalDate> dates) {
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);
        List<AvailabilityDate> availabilities = availabilityService.check(crew, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.calculate(availabilities, dates);
    }

    /**
     * Create and save a new booking
     *
     * @param authUser Logged in user
     * @param crew Crew to book
     * @param guests Number of guests
     * @param dates Dates to book
     * @return Order
     */
    public Order createBooking(AuthUser authUser, Long crew, Integer guests, List<LocalDate> dates) {
        User user = TransformUser.authToUser(authUser);
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);

        List<AvailabilityDate> availabilities = availabilityService.check(crew, dates);

        CreateCrewBookingParams params = CreateCrewBookingParams.builder()
                .crew(crew)
                .guests(guests)
                .dates(dates)
                .availabilities(availabilities)
                .build();

        Order order = bookSkipperService.createBooking(user, params);
        if (order == null) return null;
        return orderService.save(order);
    }
}
