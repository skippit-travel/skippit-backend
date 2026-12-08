package com.skippit.rest.bookings;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.booking.BookingDto;
import com.skippit.dto.filters.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.book.BookingService;
import com.skippit.transform.booking.TransformBooking;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(value = "/api/business/bookings")
public class BusinessBookingsRest {
    private final MediaUrls mediaUrls;

    private final BookingService bookingService;

    public BusinessBookingsRest(BookingService bookingService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.bookingService = bookingService;
    }

    @GetMapping
    public Page<BookingDto> get(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            String quickFilter,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort
    ) {
        if (!user.isBusiness()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return bookingService.findForUser(user.getId(), pageFilters, quickFilter, sort);
    }

    @GetMapping("/{id}")
    public BookingDto get(@CurrentUser AuthUser user, @PathVariable Long id) {
        return bookingService.findByIdAndProductUser(id, user.getId())
            .map(mediaItem -> TransformBooking.toBookingDetails(mediaItem, mediaUrls))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
