package com.tnt.skipper.rest.bookings;

import com.tnt.skipper.dto.booking.BookingDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.book.BookingService;
import com.tnt.skipper.transform.booking.TransformBooking;
import com.tnt.skipper.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
     * Retrieve bookings for the authenticated user.
     *
     * @param user        AuthUser
     * @param pageFilters PageFilters
     * @param sort        String[]
     * @return Page<BookingDto>
     */
    @GetMapping
    public ResponseEntity<Page<BookingDto>> get(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort
    ) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        Page<BookingDto> orders = bookingService.findForUser(user.getId(), pageable)
                .map(TransformBooking::toDto);
        return ResponseEntity.ok(orders);
    }
}

