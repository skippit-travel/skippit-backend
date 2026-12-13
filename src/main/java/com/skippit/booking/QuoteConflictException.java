package com.skippit.booking;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class QuoteConflictException extends ResponseStatusException {
    public QuoteConflictException(String reason) {
        super(HttpStatus.CONFLICT, reason);
    }
}
