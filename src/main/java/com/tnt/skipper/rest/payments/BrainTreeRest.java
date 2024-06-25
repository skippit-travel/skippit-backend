package com.tnt.skipper.rest.payments;

import com.braintreegateway.*;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.book.PaymentStatus;
import com.tnt.skipper.service.book.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/payments/braintree")
public class BrainTreeRest {

    @Value("${braintree.merchant-id}")
    private String merchantId;

    @Value("${braintree.public-key}")
    private String publicKey;

    @Value("${braintree.private-key}")
    private String privateKey;

    private static BraintreeGateway gateway;
    private final BookingService bookingService;

    /**
     * Constructor
     *
     * @param bookingService BookingService
     */
    @Autowired
    public BrainTreeRest(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     *
     * @return
     */
    private BraintreeGateway getGateway() {
        if ( gateway == null ) {
            gateway = new BraintreeGateway(
                    Environment.SANDBOX,
                    merchantId,
                    publicKey,
                    privateKey
            );
        }
        return gateway;
    }

    /**
     *
     * @return
     */
    @GetMapping("/client_token")
    public ResponseEntity generateClientToken() {
        String clientToken = getGateway().clientToken().generate();
        return ResponseEntity.ok(clientToken);
    }

    /**
     * @param bookingId
     * @param nonce
     * @param settle
     * @return
     */
    @PostMapping("/checkout")
    public ResponseEntity checkOut(@RequestParam("bookingId") Long bookingId, @RequestParam("nonce") String nonce, @RequestParam("settle") boolean settle) {
        TransactionRequest request = new TransactionRequest()
                .amount(new BigDecimal("10.00"))
                .paymentMethodNonce(nonce)
                .options()
                .submitForSettlement(settle)
                .done();

        Result<Transaction> result = getGateway().transaction().sale(request);
        if (result.isSuccess()) {
            String braintreeId = result.getTarget().getId();
            Booking booking = bookingService.findOne(bookingId);
            booking.setBraintreeId(braintreeId);
            if ( settle ) {
                booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            }
            bookingService.save(booking);
        }

        return ResponseEntity.ok(result);
    }

    /**
     *
     * @param bookingId
     * @return
     */
    @PostMapping(value = "/checkout/settle", params = {"bookingId"})
    public ResponseEntity checkOut(@RequestParam("bookingId") Long bookingId) {
        Booking booking = bookingService.findOne(bookingId);
        Result<Transaction> result = getGateway().transaction().submitForSettlement(booking.getBraintreeId());
        if ( result.isSuccess() ) {
            booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            bookingService.save(booking);
            return ResponseEntity.ok(HttpStatus.OK);
        }

        // TODO: Investigate and return proper error codes
        return ResponseEntity.ok(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}