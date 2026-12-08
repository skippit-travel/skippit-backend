package com.skippit.rest.bookings;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.booking.BookingDto;
import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.product.crew.UserInfoDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.book.BookingRequestFacade;
import com.skippit.service.book.BookingService;
import com.skippit.transform.booking.TransformBooking;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/bookings")
public class BookingsRest {
    private final MediaUrls mediaUrls;

    private final BookingService bookingService;
    private final BookingRequestFacade bookingRequestFacade;

    public BookingsRest(BookingService bookingService, BookingRequestFacade bookingRequestFacade, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.bookingService = bookingService;
        this.bookingRequestFacade = bookingRequestFacade;
    }

    @GetMapping("/overview")
    public ObjectNode overview(
            @RequestParam("product") Long productId,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) String departure,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return bookingRequestFacade.overview(productId, from, to, guests, departure, locale);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObjectNode create(@CurrentUser AuthUser authUser, @RequestBody CreateBookingDto dto) {
        return bookingRequestFacade.create(authUser, dto);
    }

    @GetMapping("/{bookingId}")
    public BookingDto get(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return bookingService.findByIdForUser(bookingId, user.getId())
                .map(booking -> TransformBooking.toBookingDetails(booking, mediaUrls))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{bookingId}/me-info")
    public UserInfoDto getMeInfo(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return UserInfoDto.builder()
                .isBusiness(bookingService.findByIdAndProductUser(bookingId, user.getId()).isPresent())
                .build();
    }

    @PutMapping("/{bookingId}/approve")
    public BookingDto approve(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return bookingRequestFacade.approve(user, bookingId);
    }

    @PutMapping("/{bookingId}/reject")
    public BookingDto reject(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return bookingRequestFacade.reject(user, bookingId);
    }

    @PutMapping("/{bookingId}/cancel")
    public BookingDto cancel(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return bookingRequestFacade.cancel(user, bookingId);
    }
}
