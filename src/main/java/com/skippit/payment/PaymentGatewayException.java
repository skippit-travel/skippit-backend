package com.skippit.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PaymentGatewayException extends ResponseStatusException {
    private final boolean refused;

    public PaymentGatewayException(String reason, Throwable cause, boolean refused) {
        super(HttpStatus.BAD_GATEWAY, reason, cause);
        this.refused = refused;
    }

    public boolean refused() {
        return refused;
    }
}
