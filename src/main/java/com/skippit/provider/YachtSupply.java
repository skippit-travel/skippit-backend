package com.skippit.provider;

import com.skippit.booking.Booking;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class YachtSupply {
    private final Map<ProviderType, BookingProvider> providers;

    public YachtSupply(List<BookingProvider> providers) {
        this.providers = providers.stream().collect(Collectors.toMap(BookingProvider::type, Function.identity()));
    }

    public boolean books(Booking booking) {
        return provider(booking).isPresent();
    }

    public boolean books(ProviderConnection connection) {
        return connection != null && Optional.ofNullable(providers.get(connection.getProvider()))
                .filter(provider -> provider.books(connection))
                .isPresent();
    }

    public void hold(Booking booking) {
        provider(booking).ifPresent(provider -> provider.hold(booking));
    }

    public void holdAgain(Booking booking) {
        provider(booking).ifPresent(provider -> provider.holdAgain(booking));
    }

    public void confirm(Booking booking) {
        provider(booking).ifPresent(provider -> provider.confirm(booking));
    }

    public void release(Booking booking) {
        provider(booking).ifPresent(provider -> provider.release(booking));
    }

    public Optional<SupplierState> check(Booking booking) {
        return provider(booking).flatMap(provider -> provider.check(booking));
    }

    public Map<Long, SupplierState> states(Collection<Booking> bookings) {
        Map<Long, SupplierState> states = new HashMap<>();
        bookings.stream()
                .filter(booking -> booking.getBookingConnection() != null)
                .collect(Collectors.groupingBy(booking -> booking.getBookingConnection().getProvider(),
                        Collectors.mapping(Booking::getId, Collectors.toList())))
                .forEach((type, ids) -> Optional.ofNullable(providers.get(type)).ifPresent(provider -> states.putAll(provider.states(ids))));
        return states;
    }

    private Optional<BookingProvider> provider(Booking booking) {
        ProviderConnection connection = booking.getBookingConnection();
        if (connection == null) return Optional.empty();
        return Optional.ofNullable(providers.get(connection.getProvider()))
                .filter(provider -> provider.books(connection));
    }
}
