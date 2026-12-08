package com.skippit.rest.bookings;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.booking.BookingDetailsResponse;
import com.skippit.dto.booking.BookingResponse;
import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.product.crew.UserInfoDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.book.BookingService;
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

    public BookingsRest(BookingService bookingService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.bookingService = bookingService;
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
        return bookingService.overview(productId, from, to, guests, departure, locale);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObjectNode create(@CurrentUser AuthUser authUser, @RequestBody CreateBookingDto dto) {
        return bookingService.create(authUser, dto);
    }

    @GetMapping("/{bookingId}")
    public BookingDetailsResponse get(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return bookingService.findByIdForUser(bookingId, user.getId())
                .map(booking -> BookingDetailsResponse.from(booking, mediaUrls))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{bookingId}/me-info")
    public UserInfoDto getMeInfo(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return UserInfoDto.builder()
                .isBusiness(bookingService.findByIdAndProductUser(bookingId, user.getId()).isPresent())
                .build();
    }

    @PutMapping("/{bookingId}/approve")
    public BookingResponse approve(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return BookingResponse.from(bookingService.approve(user, bookingId), mediaUrls);
    }

    @PutMapping("/{bookingId}/reject")
    public BookingResponse reject(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return BookingResponse.from(bookingService.reject(user, bookingId), mediaUrls);
    }

    @PutMapping("/{bookingId}/cancel")
    public BookingResponse cancel(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return BookingResponse.from(bookingService.cancel(user, bookingId), mediaUrls);
    }
}
