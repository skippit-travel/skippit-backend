package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.booking.CreateCrewBookingParams;
import com.tnt.skipper.dto.booking.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.availability.ProductAvailabilityFactory;
import com.tnt.skipper.service.availability.ProductAvailabilityService;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Service(CrewBookFacade.SPRING_KEY)
public class CrewBookFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CrewBookFacade";

    private final BookingService bookingService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     */
    public CrewBookFacade(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     *
     * @param crew Crew for which to check availability
     * @param dates List<LocalDate>
     * @return The eurocents for {@param crew} in {@param from} {@param to}
     */
    public OfferDto getOffer(Long crew, List<LocalDate> dates) {
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookService bookSkipperService = BookServiceFactory.get(Product.SKIPPER);
        List<AvailabilityDate> availabilities = availabilityService.check(crew, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.calculate(availabilities, dates);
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
        ProductAvailabilityService availabilityService = ProductAvailabilityFactory.get(Product.SKIPPER);
        BookService bookSkipperService = BookServiceFactory.get(Product.SKIPPER);

        List<AvailabilityDate> availabilities = availabilityService.check(crew, dates);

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
