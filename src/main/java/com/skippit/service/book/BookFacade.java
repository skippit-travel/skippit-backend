package com.skippit.service.book;

import com.skippit.dto.booking.CreateProductBookingParams;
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
@Service(BookFacade.SPRING_KEY)
public class BookFacade {
    public static final String SPRING_KEY = "com.skippit.service.book.BookFacade";

    private final BookingService bookingService;
    private final GenericAvailabilityService genericAvailabilityService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     * @param genericAvailabilityService GenericAvailabilityService
     */
    @Autowired
    public BookFacade(BookingService bookingService, GenericAvailabilityService genericAvailabilityService) {
        this.bookingService = bookingService;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    /**
     * Creates an offer for the specified product and dates.
     *
     * @param type ProductType
     * @param product Long
     * @param dates List<LocalDate>
     * @return Offer
     */
    public Offer createOffer(ProductType type, Long product, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(type);
        List<AvailabilityDate> availabilities = genericAvailabilityService.check(product, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.createOffer(availabilities, dates);
    }

    /**
     * Create and save a new booking
     *
     * @param user Client user
     * @param product Product id to book
     * @param guests Number of guests
     * @param dates Dates to book
     * @return Order
     */
    public Booking createBooking(User user, Long product, Integer guests, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(ProductType.SKIPPER);
        List<AvailabilityDate> availabilities = genericAvailabilityService.check(product, dates);
        CreateProductBookingParams params = CreateProductBookingParams.builder()
                .product(product)
                .guests(guests)
                .dates(dates)
                .availabilities(availabilities)
                .build();

        Booking booking = bookSkipperService.createBooking(user, params);
        if (booking == null) return null;
        return bookingService.save(booking);
    }
}
