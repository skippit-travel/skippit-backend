package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.CreateBookingParams;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
public interface BookingService {
	List<Product> getTypes();
	List<AvailabilityPeriod> check(Long account, List<LocalDate> days);
	OfferDto calculate(List<AvailabilityPeriod> availabilities, List<LocalDate> days);
    Order createBooking(User user, CreateBookingParams bookingParams);
}
