package com.skippit.booking;

import com.skippit.common.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/business/bookings")
public class BusinessBookingsRest {
    private final BookingService bookingService;

    public BusinessBookingsRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public Page<BookingResponse> get(
            @CurrentUser AuthUser user,
            @Valid PageFilters pageFilters,
            String quickFilter,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        if (!user.isBusiness()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return bookingService.findForUser(user.getId(), pageFilters, quickFilter, sort, locale);
    }

    @GetMapping("/{id}")
    public BookingDetailsResponse get(
            @CurrentUser AuthUser user,
            @PathVariable Long id,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return bookingService.findDetailsByIdAndProductUser(id, user.getId(), locale)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
