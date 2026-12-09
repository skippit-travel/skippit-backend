package com.skippit.payment;

import com.braintreegateway.*;
import com.skippit.booking.Booking;
import com.skippit.booking.BookingService;
import com.skippit.booking.PaymentStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@RestController
@RequestMapping(value = "/api/payments/braintree")
public class BrainTreeRest {
    private static BraintreeGateway gateway;
    private final BookingService bookingService;
    private final BraintreeProperties properties;

    public BrainTreeRest(BookingService bookingService, BraintreeProperties properties) {
        this.bookingService = bookingService;
        this.properties = properties;
    }

    private BraintreeGateway getGateway() {
        if ( gateway == null ) {
            gateway = new BraintreeGateway(
                    new Environment(properties.url(), Environment.SANDBOX.authURL, Environment.SANDBOX.certificateFilenames, Environment.SANDBOX.getEnvironmentName()),
                    properties.merchantId(),
                    properties.publicKey(),
                    properties.privateKey()
            );
        }
        return gateway;
    }

    @GetMapping("/client_token")
    public String generateClientToken() {
        return getGateway().clientToken().generate();
    }

    @PostMapping("/checkout")
    public Result<Transaction> checkOut(@RequestParam("bookingId") Long bookingId, @RequestParam("nonce") String nonce, @RequestParam("settle") boolean settle) {
        TransactionRequest request = new TransactionRequest()
                .amount(new BigDecimal("10.00"))
                .paymentMethodNonce(nonce)
                .options()
                .submitForSettlement(settle)
                .done();

        Result<Transaction> result = getGateway().transaction().sale(request);
        if (result.isSuccess()) {
            String braintreeId = result.getTarget().getId();
            Booking booking = bookingService.findById(bookingId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            booking.setBraintreeId(braintreeId);
            if ( settle ) {
                booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            }
            bookingService.save(booking);
        }

        return result;
    }

    @PostMapping(value = "/checkout/settle", params = {"bookingId"})
    public HttpStatus checkOut(@RequestParam("bookingId") Long bookingId) {
        Booking booking = bookingService.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Result<Transaction> result = getGateway().transaction().submitForSettlement(booking.getBraintreeId());
        if ( result.isSuccess() ) {
            booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            bookingService.save(booking);
            return HttpStatus.OK;
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
