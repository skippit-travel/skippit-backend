package com.skippit.service.book;

import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.booking.CreateBookingParams;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.model.book.Booking;
import com.skippit.model.user.User;
import com.skippit.utils.booking.BookingsRestError;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author TnT
 */
public interface BookService {
	List<ProductType> getTypes();
    Optional<BookingsRestError> validate(CreateBookingDto request);
	Offer createOffer(List<AvailabilityDate> availabilities, List<LocalDate> days);
    Booking createBooking(User user, CreateBookingParams bookingParams);
}
