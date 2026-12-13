package com.skippit.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public record Trip(LocalDate from, LocalDate checkout) {
    // the database's timestamp columns hold a day more on each side: time zones shift the first, a same-day checkout reaches the last
    private static final LocalDate FIRST_STORED_DAY = LocalDate.of(-4712, 1, 2);
    private static final LocalDate LAST_STORED_DAY = LocalDate.of(294276, 12, 30);

    public static Optional<Trip> of(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to) || from.isBefore(FIRST_STORED_DAY) || to.isAfter(LAST_STORED_DAY)) return Optional.empty();
        return Optional.of(new Trip(from, from.equals(to) ? to.plusDays(1) : to));
    }

    public static Optional<Trip> optional(LocalDate from, LocalDate to) {
        if (from == null && to == null) return Optional.empty();
        return Optional.of(of(from, to).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose both dates, the return on or after the arrival")));
    }

    public long nights() {
        return ChronoUnit.DAYS.between(from, checkout);
    }

    public List<LocalDate> days() {
        return from.datesUntil(checkout).toList();
    }

    public boolean startsBefore(LocalDate day) {
        return from.isBefore(day);
    }
}
