package com.skippit.security.service;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.RateLimit;
import com.skippit.security.utils.ClientAddresses;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimiter {
    private final Map<Key, Window> windows = new ConcurrentHashMap<>();
    private final String clientAddressHeader;

    public RateLimiter(SkippitProperties skippitProperties) {
        this.clientAddressHeader = skippitProperties.getSecurity().getClientAddressHeader();
    }

    public void checkAddress(RateLimit limit, HttpServletRequest request) {
        ClientAddresses.findPublic(request, clientAddressHeader).ifPresent(address -> {
            if (!tryAcquire(limit, address)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            }
        });
    }

    public boolean tryAcquire(RateLimit limit, String subject) {
        Instant now = Instant.now();
        Window window = windows.compute(key(limit, subject), (key, current) ->
                current == null || current.isOver(now)
                        ? new Window(now.plus(limit.getPeriod()), new Semaphore(limit.getAttempts()))
                        : current);
        return window.permits.tryAcquire();
    }

    public void releaseAddress(RateLimit limit, HttpServletRequest request) {
        ClientAddresses.findPublic(request, clientAddressHeader).ifPresent(address -> release(limit, address));
    }

    public void release(RateLimit limit, String subject) {
        windows.computeIfPresent(key(limit, subject), (key, window) -> {
            if (window.permits.availablePermits() < limit.getAttempts()) {
                window.permits.release();
            }
            return window;
        });
    }

    public void reset(RateLimit limit, String subject) {
        windows.remove(key(limit, subject));
    }

    @Scheduled(fixedDelay = 10, timeUnit = TimeUnit.MINUTES)
    public void removeEndedWindows() {
        Instant now = Instant.now();
        windows.values().removeIf(window -> window.isOver(now));
    }

    // Upper case, as the case-insensitive user lookup compares: lower case would give an email spelled with "ſ" for "s" a count of its own.
    private static Key key(RateLimit limit, String subject) {
        return new Key(limit, subject.toUpperCase(Locale.ROOT));
    }

    private record Key(RateLimit limit, String subject) {}

    private record Window(Instant endsAt, Semaphore permits) {
        boolean isOver(Instant now) {
            return !now.isBefore(endsAt);
        }
    }
}
