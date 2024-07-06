package com.skippit.rest.bookings;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.booking.BookingDto;
import com.skippit.model.book.Booking;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.book.BookingService;
import com.skippit.transform.booking.TransformBooking;
import com.skippit.utils.RestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/bookings")
public class BusinessBookingsRest {

	private final BookingService bookingService;

	/**
	 * Constructor
	 *
	 * @param bookingService OrderService
	 */
	@Autowired
	public BusinessBookingsRest(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Page<BookingDto>> get(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            String quickFilter,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort,
            @RequestHeader(value = "Timezone", required = false) String timezone
    ) {
        if (!RestUtils.isBusiness(user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
		Page<BookingDto> orders = bookingService.findForUser(user.getId(), pageFilters, quickFilter, sort, timezone);
		return ResponseEntity.ok(orders);
	}

    /**
     * Get an order by id for logged-in user
     *
     * @param user Logged in user
     * @param id Booking id
     * @return ResponseEntity<BookingDto>
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {
        Optional<Booking> order = bookingService.findByIdAndCrewUser(id, user.getId());
        return order.map(TransformBooking::toBookingDetails)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
