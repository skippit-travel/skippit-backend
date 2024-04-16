package com.tnt.skipper.rest.book.payments;

import com.braintreegateway.*;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.order.PaymentStatus;
import com.tnt.skipper.service.order.OrderService;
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
    private OrderService orderService;

    /**
     * Constructor
     *
     * @param orderService
     */
    @Autowired
    public BrainTreeRest(OrderService orderService) {
        this.orderService = orderService;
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
     * @param orderId
     * @param nonce
     * @param settle
     * @return
     */
    @PostMapping("/checkout")
    public ResponseEntity checkOut(@RequestParam("order") Long orderId, @RequestParam("nonce") String nonce, @RequestParam("settle") boolean settle) {
        TransactionRequest request = new TransactionRequest()
                .amount(new BigDecimal("10.00"))
                .paymentMethodNonce(nonce)
                .options()
                .submitForSettlement(settle)
                .done();

        Result<Transaction> result = getGateway().transaction().sale(request);
        if (result.isSuccess()) {
            String braintreeId = result.getTarget().getId();
            Order order = orderService.findOne(orderId);
            order.setBraintreeId(braintreeId);
            if ( settle ) {
                order.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            }
//            orderService.updateBookStatus(orderId, BookStatus.PAYMENT_CONFIRMED);
            orderService.save(order);
        }

        return ResponseEntity.ok(result);
    }

    /**
     *
     * @param orderId
     * @return
     */
    @PostMapping(value = "/checkout/settle", params = {"order"})
    public ResponseEntity checkOut(@RequestParam("order") Long orderId) {
        Order order = orderService.findOne(orderId);
        Result<Transaction> result = getGateway().transaction().submitForSettlement(order.getBraintreeId());
        if ( result.isSuccess() ) {
            order.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            orderService.save(order);
            return ResponseEntity.ok(HttpStatus.OK);
        }

        // TODO: Investigate and return proper error codes
        return ResponseEntity.ok(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}