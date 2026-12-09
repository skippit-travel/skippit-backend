package com.skippit.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("braintree")
public record BraintreeProperties(String url, String merchantId, String publicKey, String privateKey) {
}
