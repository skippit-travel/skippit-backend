package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.booking.CreateBookingParams;
import com.tnt.skipper.dto.booking.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.user.User;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
public interface BookService {
	List<Product> getTypes();
	OfferDto calculate(List<AvailabilityDate> availabilities, List<LocalDate> days);
    Booking createBooking(User user, CreateBookingParams bookingParams);
}
