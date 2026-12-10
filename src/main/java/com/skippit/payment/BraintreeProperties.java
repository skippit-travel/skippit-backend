package com.skippit.payment;

import com.braintreegateway.Environment;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("braintree")
public record BraintreeProperties(String environment, String url, String merchantId, String publicKey, String privateKey) {
    public Environment gatewayEnvironment() {
        Environment base = Environment.parseEnvironment(environment);
        return new Environment(url, base.authURL, base.certificateFilenames, base.getEnvironmentName());
    }
}
