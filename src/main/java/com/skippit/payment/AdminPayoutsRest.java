package com.skippit.payment;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/payouts")
public class AdminPayoutsRest {
    private final PayoutService payoutService;

    public AdminPayoutsRest(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @GetMapping
    public List<AdminPayoutResponse> get() {
        return payoutService.findAll();
    }

    @PutMapping("/{bookingId}")
    public void markPaid(@PathVariable Long bookingId, @RequestBody @Valid PayoutDto dto) {
        payoutService.markPaid(bookingId, dto);
    }

    @DeleteMapping("/{bookingId}")
    public void undo(@PathVariable Long bookingId) {
        payoutService.undo(bookingId);
    }
}
