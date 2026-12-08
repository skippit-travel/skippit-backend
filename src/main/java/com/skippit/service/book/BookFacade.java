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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookFacade {
    private final BookingService bookingService;
    private final ProductService productService;
    private final GenericAvailabilityService genericAvailabilityService;

    public BookFacade(BookingService bookingService, ProductService productService, GenericAvailabilityService genericAvailabilityService) {
        this.bookingService = bookingService;
        this.productService = productService;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    public Offer createOffer(ProductType type, Long product, List<LocalDate> dates) {
        BookService bookSkipperService = BookServiceFactory.get(type);
        List<AvailabilityDate> availabilities = genericAvailabilityService.check(product, dates);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return bookSkipperService.createOffer(availabilities, dates);
    }

    public void createBookingChecks(ProductType type, Long userId, CreateBookingDto request, List<LocalDate> dates) {
        var isProductAvailable = productService.isProductAvailable(request.getProduct(), dates);
        if (!isProductAvailable) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        var isTryingToBookSelf = productService.isSelf(request.getProduct(), userId);
        if (isTryingToBookSelf) throw new ResponseStatusException(HttpStatus.FORBIDDEN);

        BookServiceFactory.get(type).validate(request);
    }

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
