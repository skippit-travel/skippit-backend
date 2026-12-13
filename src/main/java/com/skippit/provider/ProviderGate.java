package com.skippit.provider;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@Component
public class ProviderGate {
    public enum Lane { PRIORITY, BACKGROUND }

    private static final Duration LEASE = Duration.ofMinutes(3);
    private static final Duration WAITER_LIFETIME = Duration.ofSeconds(20);
    private static final Duration PRIORITY_WAIT = Duration.ofMinutes(2);
    private static final Duration BACKGROUND_WAIT = Duration.ofMinutes(10);
    private static final long POLL_MILLIS = 100;
    private static final int PRIORITY_WAITERS = 4;

    private final JdbcTemplate jdbc;
    private final TransactionTemplate newTransaction;
    private final Semaphore priorityWaiters = new Semaphore(PRIORITY_WAITERS);

    public ProviderGate(JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public <T> T call(String account, Lane lane, Supplier<T> call) {
        String holder = UUID.randomUUID().toString();
        if (lane == Lane.PRIORITY && !priorityWaiters.tryAcquire()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The supplier is busy, try again");
        }
        try {
            acquire(account, lane, holder);
        }
        finally {
            if (lane == Lane.PRIORITY) priorityWaiters.release();
        }
        try {
            return call.get();
        }
        finally {
            inNewTransaction(() -> jdbc.update("UPDATE skp_provider_gate SET holder = NULL, lease_until = NULL WHERE account = ? AND holder = ?", account, holder));
        }
    }

    private void acquire(String account, Lane lane, String holder) {
        inNewTransaction(() -> jdbc.update("INSERT INTO skp_provider_gate (account) VALUES (?) ON CONFLICT DO NOTHING", account));
        long deadline = System.nanoTime() + (lane == Lane.PRIORITY ? PRIORITY_WAIT : BACKGROUND_WAIT).toNanos();
        try {
            while (true) {
                if (lane == Lane.PRIORITY) {
                    inNewTransaction(() -> jdbc.update(
                            "INSERT INTO skp_provider_gate_waiter (id, account, expires_at) VALUES (?, ?, localtimestamp + ?::interval) " +
                            "ON CONFLICT (id) DO UPDATE SET expires_at = excluded.expires_at",
                            holder, account, WAITER_LIFETIME.toSeconds() + " seconds"));
                }
                if (tryTake(account, lane, holder)) return;
                if (System.nanoTime() > deadline) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The supplier is busy, try again");
                }
                Thread.sleep(POLL_MILLIS);
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Interrupted while waiting for the supplier");
        }
        finally {
            if (lane == Lane.PRIORITY) {
                inNewTransaction(() -> jdbc.update("DELETE FROM skp_provider_gate_waiter WHERE id = ? OR expires_at < localtimestamp", holder));
            }
        }
    }

    private boolean tryTake(String account, Lane lane, String holder) {
        String yieldToBookings = lane == Lane.BACKGROUND
                ? " AND NOT EXISTS (SELECT 1 FROM skp_provider_gate_waiter w WHERE w.account = ? AND w.expires_at > localtimestamp)"
                : "";
        Object[] arguments = lane == Lane.BACKGROUND
                ? new Object[]{holder, LEASE.toSeconds() + " seconds", account, account}
                : new Object[]{holder, LEASE.toSeconds() + " seconds", account};
        Integer taken = inNewTransaction(() -> jdbc.update(
                "UPDATE skp_provider_gate SET holder = ?, lease_until = localtimestamp + ?::interval " +
                "WHERE account = ? AND (holder IS NULL OR lease_until < localtimestamp)" + yieldToBookings,
                arguments));
        return Objects.equals(taken, 1);
    }

    private <T> T inNewTransaction(Supplier<T> statement) {
        return newTransaction.execute(status -> statement.get());
    }
}
