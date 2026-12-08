package com.skippit.rest.payments;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("braintree")
public record BraintreeProperties(String merchantId, String publicKey, String privateKey) {
}
