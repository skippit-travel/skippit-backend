package com.skippit.rest.bookings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.booking.BookingDto;
import com.skippit.dto.filters.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.book.BookingService;
import com.skippit.transform.booking.TransformBooking;
import com.skippit.utils.RepositoryUtils;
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
    private final MediaUrls mediaUrls;


    private final BookingService bookingService;

    /**
     * Constructor
     *
     * @param bookingService OrderService
     */
    @Autowired
    public UserBookingsRest(BookingService bookingService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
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
                .map(mediaItem -> TransformBooking.toDto(mediaItem, mediaUrls));
        return ResponseEntity.ok(orders);
    }
}

