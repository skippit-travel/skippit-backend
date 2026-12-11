package com.skippit.security.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum RateLimit {
    FAILED_LOGINS_PER_ADDRESS(20, Duration.ofMinutes(15)),
    // Above what one address can fail in an hour, so one address alone cannot lock someone else out.
    FAILED_LOGINS_PER_EMAIL(120, Duration.ofHours(1)),
    REGISTRATIONS_PER_ADDRESS(20, Duration.ofHours(1)),
    PASSWORD_RESETS_PER_ADDRESS(20, Duration.ofHours(1)),
    PASSWORD_RESET_EMAILS_PER_USER(5, Duration.ofHours(1)),
    NEWSLETTER_SIGN_UPS_PER_ADDRESS(20, Duration.ofHours(1));

    private final int attempts;
    private final Duration period;
}
