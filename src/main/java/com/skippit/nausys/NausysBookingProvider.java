package com.skippit.nausys;

import com.skippit.booking.Booking;
import com.skippit.config.SkippitProperties;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservation;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservationList;
import com.skippit.provider.BookingProvider;
import com.skippit.provider.ExternalRef;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderType;
import com.skippit.provider.SupplierState;
import com.skippit.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class NausysBookingProvider implements BookingProvider {
    private static final Logger logger = LoggerFactory.getLogger(NausysBookingProvider.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String CURRENCY = "EUR";
    private final NausysClient nausysClient;
    private final NausysReservationService reservationService;
    private final ExternalRefRepository refs;
    private final boolean enabled;

    public NausysBookingProvider(
            NausysClient nausysClient,
            NausysReservationService reservationService,
            ExternalRefRepository refs,
            SkippitProperties skippitProperties
    ) {
        this.nausysClient = nausysClient;
        this.reservationService = reservationService;
        this.refs = refs;
        this.enabled = skippitProperties.getNausys().getBookings().isEnabled();
    }

    @Override
    public ProviderType type() {
        return ProviderType.NAUSYS;
    }

    @Override
    public boolean books(ProviderConnection connection) {
        return enabled && connection.getProvider() == ProviderType.NAUSYS;
    }

    @Override
    public void hold(Booking booking) {
        Optional<NausysReservation> held = findHeld(booking.getId());
        if (held.isPresent()) {
            refuseIfUnapproved(held.get());
            return;
        }
        String yachtId = yachtId(booking);
        NAUSYS_RestYachtReservation info = request("createInfo/", infoRequest(booking, yachtId), "INFO");
        refuseIfDifferent(booking, info);
        // before the option is made: if its answer is lost, the saved id is the only way to find it
        reservationService.record(booking.getId(), info);
        NAUSYS_RestYachtReservation option = request(
                "createOption",
                Map.of("id", info.getId(), "uuid", info.getUuid(), "createWaitingOption", "false"),
                NausysReservation.OPTION
        );
        refuseIfUnapproved(reservationService.record(booking.getId(), option));
    }

    @Override
    public void holdAgain(Booking booking) {
        if (reservationService.findById(booking.getId()).isPresent()) {
            hold(booking);
        }
    }

    @Override
    public void confirm(Booking booking) {
        Optional<NausysReservation> option = reservationService.findById(booking.getId()).filter(NausysReservation::isOption);
        if (option.isEmpty()) return;
        refuseIfUnapproved(option.get());
        reservationService.record(booking.getId(), request("createBooking", idOf(option.get()), NausysReservation.RESERVATION));
    }

    @Override
    public void release(Booking booking) {
        findHeld(booking.getId()).filter(NausysReservation::isOption).ifPresent(option ->
            reservationService.record(booking.getId(), request("stornoOption", idOf(option), "STORNO")));
    }

    @Override
    public Optional<SupplierState> check(Booking booking) {
        Optional<NausysReservation> known = reservationService.findById(booking.getId());
        if (known.isEmpty()) return Optional.empty();
        return Optional.of(findHeld(booking.getId())
                .or(() -> reservationService.findById(booking.getId()))
                .orElse(known.get())
                .state());
    }

    @Override
    public Map<Long, SupplierState> states(Collection<Long> bookingIds) {
        return reservationService.findAllById(bookingIds).stream()
                .collect(Collectors.toMap(NausysReservation::getBookingId, NausysReservation::state));
    }

    private String yachtId(Booking booking) {
        ProviderConnection connection = booking.getBookingConnection();
        if (!NausysCatalogue.ACCOUNT.equals(connection.getAccount())) {
            throw refused("createInfo/", "connection " + connection.getId() + " uses an account this server has no credentials for");
        }
        return refs.findByConnectionIdAndVesselId(connection.getId(), booking.getVessel().getId())
                .map(ExternalRef::getExternalKey)
                .orElseThrow(() -> refused("createInfo/", "connection " + connection.getId() + " does not know vessel " + booking.getVessel().getId()));
    }

    private static void refuseIfUnapproved(NausysReservation option) {
        if (option.awaitsApproval()) {
            throw refused("createOption", "the charter company has not approved option " + option.getNausysId() + " yet");
        }
    }

    private Optional<NausysReservation> findHeld(Long bookingId) {
        return reservationService.findById(bookingId)
                .flatMap(known -> Stream.of("reservations", "options")
                        .flatMap(list -> readReservations(list, known.getNausysId()).stream())
                        .filter(reservation -> known.getNausysId().equals(reservation.getId()))
                        .map(reservation -> reservationService.record(bookingId, reservation))
                        .filter(reservation -> reservation.isOption() || reservation.isReservation())
                        .findFirst());
    }

    private List<NAUSYS_RestYachtReservation> readReservations(String list, Long nausysId) {
        NAUSYS_RestYachtReservationList response = call(list, () -> nausysClient.request(
                "/yachtReservation/v6/" + list,
                Map.of("reservations", List.of(nausysId)),
                NAUSYS_RestYachtReservationList.class
        ));
        if (response == null || !"OK".equals(response.getStatus()) || response.getReservations() == null) {
            throw refused(list, response == null ? "no answer" : response.getStatus());
        }
        return response.getReservations();
    }

    private NAUSYS_RestYachtReservation request(String path, Map<String, ?> body, String expectedStatus) {
        NAUSYS_RestYachtReservation response = call(path, () -> nausysClient.request("/booking/v6/" + path, body, NAUSYS_RestYachtReservation.class));
        if (response == null) {
            throw refused(path, "no answer");
        }
        if (!expectedStatus.equals(response.getReservationStatus()) || response.getId() == null || response.getUuid() == null) {
            throw refused(path, response.getStatus() + " " + response.getReservationStatus());
        }
        return response;
    }

    private static <T> T call(String path, Supplier<T> call) {
        try {
            return call.get();
        }
        catch (RestClientException e) {
            throw refused(path, e.toString());
        }
    }

    private static void refuseIfDifferent(Booking booking, NAUSYS_RestYachtReservation info) {
        boolean inEuros = CURRENCY.equals(info.getPaymentCurrency()) && (info.getCurrency() == null || CURRENCY.equals(info.getCurrency()));
        BigDecimal customerPays = BigDecimal.valueOf(booking.getOffer().getAmount(), 2);
        if (!inEuros || info.getAgencyPrice() == null || info.getAgencyPrice().compareTo(customerPays) > 0) {
            throw refused("createInfo/", "price %s %s, the customer pays %s EUR for the yacht"
                    .formatted(info.getAgencyPrice(), info.getPaymentCurrency(), customerPays));
        }
        if (!isOn(info.getPeriodFrom(), DATE.format(booking.getFrom())) || !isOn(info.getPeriodTo(), DATE.format(booking.getTo()))) {
            throw refused("createInfo/", "other dates: %s to %s".formatted(info.getPeriodFrom(), info.getPeriodTo()));
        }
    }

    private static boolean isOn(String dateTime, String date) {
        return dateTime != null && dateTime.startsWith(date);
    }

    private static Map<String, Object> idOf(NausysReservation reservation) {
        return Map.of("id", reservation.getNausysId(), "uuid", reservation.getUuid());
    }

    private static Map<String, Object> infoRequest(Booking booking, String yachtId) {
        User customer = booking.getUser();
        return Map.of(
                "client", Map.of(
                        "name", Objects.requireNonNullElse(customer.getUserDetails().getFirstName(), ""),
                        "surname", Objects.requireNonNullElse(customer.getUserDetails().getLastName(), ""),
                        "company", "false",
                        "email", customer.getCredentials().findContactEmail().orElse("")
                ),
                "periodFrom", DATE.format(booking.getFrom()),
                "periodTo", DATE.format(booking.getTo()),
                "yachtID", Long.valueOf(yachtId)
        );
    }

    private static ResponseStatusException refused(String call, String reason) {
        logger.warn("Nausys refused {}: {}", call, reason);
        return new ResponseStatusException(HttpStatus.FAILED_DEPENDENCY, "Nausys refused " + call);
    }
}
