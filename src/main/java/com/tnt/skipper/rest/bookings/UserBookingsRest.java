package com.tnt.skipper.rest.bookings;

import com.tnt.skipper.dto.booking.BookingDto;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.book.BookingService;
import com.tnt.skipper.transform.booking.TransformBooking;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/user/bookings")
public class UserBookingsRest {

    private final BookingService bookingService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     */
    @Autowired
    public UserBookingsRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     *
     * @param user Logged in user
     * @return The response
     */
    @GetMapping
    public ResponseEntity<List<BookingDto>> get(@CurrentUser AuthUser user) {
        List<BookingDto> orders = bookingService.findForUser(user.getId())
                .stream()
                .map(TransformBooking::toDto)
                .toList();
        return ResponseEntity.ok(orders);
    }
}

