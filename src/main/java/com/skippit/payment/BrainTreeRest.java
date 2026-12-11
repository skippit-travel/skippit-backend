package com.skippit.payment;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/payments/braintree")
public class BrainTreeRest {
    private final CheckoutService checkoutService;

    public BrainTreeRest(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping("/client_token")
    public String generateClientToken() {
        return checkoutService.clientToken();
    }

    @PostMapping("/checkout")
    public void checkOut(@CurrentUser AuthUser user, @RequestParam("bookingId") Long bookingId, @RequestParam("nonce") String nonce) {
        checkoutService.checkout(user.getId(), bookingId, nonce);
    }
}
