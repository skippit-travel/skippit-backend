package com.skippit.provider;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SupplierBusyException extends ResponseStatusException {
    public SupplierBusyException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, "The supplier is busy, try again");
    }
}
