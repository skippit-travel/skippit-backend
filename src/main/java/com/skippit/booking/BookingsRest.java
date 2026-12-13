package com.skippit.booking;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.user.UserInfoDto;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/bookings")
public class BookingsRest {
    private final BookingService bookingService;

    public BookingsRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/overview")
    public BookingOverviewResponse overview(
            @CurrentUser AuthUser user,
            @RequestParam("product") Long productId,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) String departure,
            @RequestParam(required = false) Long skipper,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return bookingService.overview(user, productId, from, to, guests, departure, skipper, locale);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedBookingResponse create(@CurrentUser AuthUser authUser, @RequestBody CreateBookingDto dto) {
        return bookingService.create(authUser, dto);
    }

    @PostMapping("/trips")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedTripResponse createTrip(@CurrentUser AuthUser authUser, @Valid @RequestBody CreateTripDto dto) {
        return bookingService.createTrip(authUser, dto);
    }

    @GetMapping("/{bookingId}")
    public BookingDetailsResponse get(
            @CurrentUser AuthUser user,
            @PathVariable Long bookingId,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return bookingService.findDetailsForUser(bookingId, user.getId(), locale)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{bookingId}/me-info")
    public UserInfoDto getMeInfo(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        return UserInfoDto.builder()
                .isBusiness(bookingService.findByIdAndProductUser(bookingId, user.getId()).isPresent())
                .build();
    }

    @PutMapping("/{bookingId}/approve")
    public BookingResponse approve(@CurrentUser AuthUser user, @PathVariable Long bookingId, @RequestParam(defaultValue = "en") Locale locale) {
        return bookingService.approve(user, bookingId, locale);
    }

    @PutMapping("/{bookingId}/reject")
    public BookingResponse reject(@CurrentUser AuthUser user, @PathVariable Long bookingId, @RequestParam(defaultValue = "en") Locale locale) {
        return bookingService.reject(user, bookingId, locale);
    }

    @PutMapping("/{bookingId}/cancel")
    public BookingResponse cancel(@CurrentUser AuthUser user, @PathVariable Long bookingId, @RequestParam(defaultValue = "en") Locale locale) {
        return bookingService.cancel(user, bookingId, locale);
    }
}
