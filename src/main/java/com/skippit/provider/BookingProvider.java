package com.skippit.provider;

import com.skippit.booking.Booking;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface BookingProvider {
    ProviderType type();

    boolean books(ProviderConnection connection);

    void hold(Booking booking);

    void holdAgain(Booking booking);

    void confirm(Booking booking);

    void release(Booking booking);

    Optional<SupplierState> check(Booking booking);

    Map<Long, SupplierState> states(Collection<Long> bookingIds);
}
