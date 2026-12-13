package com.skippit.provider;

import com.skippit.booking.Booking;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtSchedule;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
        return provider(booking.getBookingConnection()).isPresent();
    }

    public boolean books(ProviderConnection connection) {
        return provider(connection).isPresent();
    }

    public Optional<SupplierQuote> quote(Yacht listing, YachtSchedule schedule, LocalDate from, LocalDate checkout, int guests) {
        return provider(listing.getBookingConnection()).flatMap(provider -> provider.quote(listing, schedule, from, checkout, guests));
    }

    public SupplierReply hold(Booking booking) {
        return require(booking).hold(booking);
    }

    public SupplierReply confirm(Booking booking) {
        return require(booking).confirm(booking);
    }

    public SupplierReply release(Booking booking) {
        return require(booking).release(booking);
    }

    public SupplierReply lookup(Booking booking) {
        return require(booking).lookup(booking);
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

    private BookingProvider require(Booking booking) {
        return provider(booking.getBookingConnection())
                .orElseThrow(() -> SupplierException.refused("The booking's supplier does not take bookings"));
    }

    private Optional<BookingProvider> provider(ProviderConnection connection) {
        if (connection == null) return Optional.empty();
        return Optional.ofNullable(providers.get(connection.getProvider()))
                .filter(provider -> provider.books(connection));
    }
}
