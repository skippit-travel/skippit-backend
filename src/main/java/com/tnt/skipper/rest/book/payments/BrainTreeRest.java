package com.tnt.skipper.rest.book.payments;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Environment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/payments/braintree")
public class BrainTreeRest {

    @Value("${braintree.merchant-id}")
    private String merchantId;

    @Value("${braintree.public-key}")
    private String publicKey;

    @Value("${braintree.private-key}")
    private String privateKey;

    private static BraintreeGateway gateway;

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
}
