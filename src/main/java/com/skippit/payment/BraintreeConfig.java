package com.skippit.payment;

import com.braintreegateway.BraintreeGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class BraintreeConfig {
    // lazy: the dev profile has no private key, and the gateway refuses to be built without one
    @Bean
    @Lazy
    public BraintreeGateway braintreeGateway(BraintreeProperties properties) {
        return new BraintreeGateway(
                properties.gatewayEnvironment(),
                properties.merchantId(),
                properties.publicKey(),
                properties.privateKey()
        );
    }
}
