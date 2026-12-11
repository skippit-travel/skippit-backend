package com.skippit.booking;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/bookings")
public class AdminBookingsRest {
    private final BookingService bookingService;

    public AdminBookingsRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<AdminBookingResponse> get() {
        return bookingService.findAllForAdmin();
    }

    @PostMapping("/{bookingId}/nausys-booking")
    public void bookAtNausys(@PathVariable Long bookingId) {
        bookingService.bookAtNausys(bookingId);
    }
}
