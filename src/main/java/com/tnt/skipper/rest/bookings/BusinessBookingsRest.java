package com.tnt.skipper.rest.bookings;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.order.BookingDto;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.book.BookingService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.TransformBooking;
import com.tnt.skipper.utils.RestUtils;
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

	private final CrewService crewService;
	private final BookingService bookingService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param bookingService OrderService
	 */
	@Autowired
	public BusinessBookingsRest(
            CrewService crewService,
            BookingService bookingService
    ) {
		this.crewService = crewService;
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
        Crew crew = crewService.findByUser(user.getId());
		Page<BookingDto> orders = bookingService.findForCrew(crew.getId(), pageFilters, quickFilter, sort, timezone);
		return ResponseEntity.ok(orders);
	}

    /**
     * Get an order by id for logged-in user
     *
     * @param user Logged in user
     * @param id Order id
     * @return ResponseEntity<OrderDto>
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {
        Optional<Booking> order = bookingService.findByIdAndCrewUser(id, user.getId());
        return order.map(TransformBooking::toDto)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
