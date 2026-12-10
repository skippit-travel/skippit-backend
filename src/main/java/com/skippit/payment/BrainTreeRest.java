package com.skippit.payment;

import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/payments/braintree")
public class BrainTreeRest {
    private final BraintreeService braintreeService;

    public BrainTreeRest(BraintreeService braintreeService) {
        this.braintreeService = braintreeService;
    }

    @GetMapping("/client_token")
    public String generateClientToken() {
        return braintreeService.clientToken();
    }

    @PostMapping("/checkout")
    public Result<Transaction> checkOut(@CurrentUser AuthUser user, @RequestParam("bookingId") Long bookingId, @RequestParam("nonce") String nonce, @RequestParam("settle") boolean settle) {
        return braintreeService.checkout(user.getId(), bookingId, nonce, settle);
    }

    @PostMapping(value = "/checkout/settle", params = {"bookingId"})
    public HttpStatus settle(@CurrentUser AuthUser user, @RequestParam("bookingId") Long bookingId) {
        braintreeService.settle(user.getId(), bookingId);
        return HttpStatus.OK;
    }
}
