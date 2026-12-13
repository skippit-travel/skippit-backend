package com.skippit.provider;

import com.skippit.booking.Booking;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtSchedule;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface BookingProvider {
    ProviderType type();

    boolean books(ProviderConnection connection);

    Optional<SupplierQuote> quote(Yacht listing, YachtSchedule schedule, LocalDate from, LocalDate checkout, int guests);

    SupplierReply hold(Booking booking);

    SupplierReply confirm(Booking booking);

    SupplierReply release(Booking booking);

    SupplierReply lookup(Booking booking);

    Map<Long, SupplierState> states(Collection<Long> bookingIds);
}
