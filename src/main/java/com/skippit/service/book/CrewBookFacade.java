package com.skippit.service.book;

import com.skippit.dto.booking.CreateCrewBookingParams;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.book.Booking;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.model.user.User;
import com.skippit.service.availability.GenericAvailabilityService;
import com.skippit.utils.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Service(CrewBookFacade.SPRING_KEY)
public class CrewBookFacade {
    public static final String SPRING_KEY = "com.skippit.service.book.CrewBookFacade";

    private final BookingService bookingService;
    private final GenericAvailabilityService genericAvailabilityService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     * @param genericAvailabilityService GenericAvailabilityService
     */
    @Autowired
    public CrewBookFacade(BookingService bookingService, GenericAvailabilityService genericAvailabilityService) {
        this.bookingService = bookingService;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    /**
     *
     * @param crew Crew for which to check availability
     * @param dates List<LocalDate>
     * @return Offer
     */
    public Offer createOffer(Long crew, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(ProductType.SKIPPER);
        List<AvailabilityDate> availabilities = genericAvailabilityService.check(crew, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.createOffer(availabilities, dates);
    }

    /**
     * Create and save a new booking
     *
     * @param user Client user
     * @param crew Crew to book
     * @param guests Number of guests
     * @param dates Dates to book
     * @return Order
     */
    public Booking createBooking(User user, Long crew, Integer guests, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(ProductType.SKIPPER);

        List<AvailabilityDate> availabilities = genericAvailabilityService.check(crew, dates);

        CreateCrewBookingParams params = CreateCrewBookingParams.builder()
                .crew(crew)
                .guests(guests)
                .dates(dates)
                .availabilities(availabilities)
                .build();

        Booking booking = bookSkipperService.createBooking(user, params);
        if (booking == null) return null;
        return bookingService.save(booking);
    }
}
