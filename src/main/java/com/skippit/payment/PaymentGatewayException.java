package com.skippit.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PaymentGatewayException extends ResponseStatusException {
    public PaymentGatewayException(String reason, Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, reason, cause);
    }
}
