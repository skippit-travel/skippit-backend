package com.skippit.booking;

import com.skippit.provider.SupplierState;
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

    @PostMapping("/{bookingId}/supplier-booking")
    public void bookWithSupplier(@PathVariable Long bookingId) {
        bookingService.bookWithSupplier(bookingId);
    }

    @PostMapping("/{bookingId}/supplier-check")
    public SupplierState checkWithSupplier(@PathVariable Long bookingId) {
        return bookingService.checkWithSupplier(bookingId);
    }
}
