package com.skippit.booking;

import com.skippit.security.utils.CurrentUser;
import com.skippit.security.model.AuthUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/bookings")
public class AdminBookingsRest {
    private final BookingService bookingService;
    private final SupplierWorkflow supplierWorkflow;

    public AdminBookingsRest(BookingService bookingService, SupplierWorkflow supplierWorkflow) {
        this.bookingService = bookingService;
        this.supplierWorkflow = supplierWorkflow;
    }

    @GetMapping
    public List<AdminBookingResponse> get() {
        return bookingService.findAllForAdmin();
    }

    @PostMapping("/{bookingId}/supplier-check")
    public AdminBookingResponse checkWithSupplier(@PathVariable Long bookingId) {
        bookingService.requireSupplierCheck(bookingId);
        supplierWorkflow.advance(bookingId, true);
        return bookingService.findForAdmin(bookingId);
    }

    @PostMapping("/{bookingId}/supplier-cancellation")
    public AdminBookingResponse acknowledgeSupplierCancellation(@CurrentUser AuthUser actor, @PathVariable Long bookingId) {
        return bookingService.acknowledgeSupplierCancellation(actor, bookingId);
    }
}
