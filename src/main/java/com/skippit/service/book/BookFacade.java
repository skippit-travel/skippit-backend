package com.skippit.service.book;

import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.booking.CreateBookingParams;
import com.skippit.dto.booking.CreateSkipperBookingParams;
import com.skippit.dto.booking.CreateProductBookingParams;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.book.Booking;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.model.user.User;
import com.skippit.service.availability.GenericAvailabilityService;
import com.skippit.service.product.ProductService;
import com.skippit.utils.ListUtils;
import com.skippit.utils.booking.BookingsRestError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author TnT
 */
@Service(BookFacade.SPRING_KEY)
public class BookFacade {
    public static final String SPRING_KEY = "com.skippit.service.book.BookFacade";

    private final BookingService bookingService;
    private final ProductService productService;
    private final GenericAvailabilityService genericAvailabilityService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     * @param productService ProductService
     * @param genericAvailabilityService GenericAvailabilityService
     */
    @Autowired
    public BookFacade(BookingService bookingService, ProductService productService, GenericAvailabilityService genericAvailabilityService) {
        this.bookingService = bookingService;
        this.productService = productService;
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

    public Optional<BookingsRestError> createBookingChecks(ProductType type, Long userId, CreateBookingDto request, List<LocalDate> dates) {
        var isProductAvailable = productService.isProductAvailable(request.getProduct(), dates);
        if (!isProductAvailable) return Optional.of(BookingsRestError.PRODUCT_NOT_AVAILABLE);

        // If product owner is the same with currently logged-in user,
        // we cannot allow to book themselves
        var isTryingToBookSelf = productService.isSelf(request.getProduct(), userId);
        if (isTryingToBookSelf) return Optional.of(BookingsRestError.TRYING_TO_BOOK_SELF);

        return BookServiceFactory.get(type).validate(request);
    }

    /**
     * Create and save a new booking
     *
     * @param type ProductType
     * @param user Client user
     * @param product Product id to book
     * @param guests Number of guests
     * @param dates Dates to book
     * @return Order
     */
    @Transactional
    public Booking createBooking(ProductType type, User user, Long product, Integer guests, Long departure, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(type);
        List<AvailabilityDate> availabilities = genericAvailabilityService.check(product, dates);

        CreateBookingParams params;
        if (ProductType.SKIPPER.equals(type)) {
            params = CreateSkipperBookingParams.builder()
                    .product(product)
                    .guests(guests)
                    .departure(departure)
                    .dates(dates)
                    .availabilities(availabilities)
                    .build();
        }
        else {
            params = CreateProductBookingParams.builder()
                    .product(product)
                    .guests(guests)
                    .dates(dates)
                    .availabilities(availabilities)
                    .build();
        }

        Booking booking = bookSkipperService.createBooking(user, params);
        if (booking == null) return null;
        return bookingService.save(booking);
    }
}
