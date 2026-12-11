package com.skippit.nausys;

import com.skippit.booking.Booking;
import com.skippit.config.SkippitProperties;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservation;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservationList;
import com.skippit.product.BookingManagerSource;
import com.skippit.product.Product;
import com.skippit.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Service
public class NausysBookingService {
    private static final Logger logger = LoggerFactory.getLogger(NausysBookingService.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String CURRENCY = "EUR";
    private final NausysClient nausysClient;
    private final NausysReservationService reservationService;
    private final boolean enabled;

    public NausysBookingService(NausysClient nausysClient, NausysReservationService reservationService, SkippitProperties skippitProperties) {
        this.nausysClient = nausysClient;
        this.reservationService = reservationService;
        this.enabled = skippitProperties.getNausys().getBookings().isEnabled();
    }

    public boolean books(Booking booking) {
        return enabled && Optional.ofNullable(booking.getProduct())
                .map(Product::getExternalSource)
                .filter(source -> source.getSource() == BookingManagerSource.NAUSYS)
                .isPresent();
    }

    public void hold(Booking booking) {
        if (!books(booking) || findHeld(booking.getId()).isPresent()) {
            return;
        }
        NAUSYS_RestYachtReservation info = request("createInfo/", infoRequest(booking), "INFO");
        refuseIfDifferent(booking, info);
        // before the option is made: if its answer is lost, the saved id is the only way to find it
        reservationService.record(booking.getId(), info);
        NAUSYS_RestYachtReservation option = request(
                "createOption",
                Map.of("id", info.getId(), "uuid", info.getUuid(), "createWaitingOption", "false"),
                NausysReservation.OPTION
        );
        reservationService.record(booking.getId(), option);
    }

    public void holdAgain(Booking booking) {
        if (books(booking) && reservationService.findById(booking.getId()).isPresent()) {
            hold(booking);
        }
    }

    public void confirm(Long bookingId) {
        findOption(bookingId).ifPresent(option ->
            reservationService.record(bookingId, request("createBooking", idOf(option), NausysReservation.RESERVATION)));
    }

    public void release(Long bookingId) {
        if (!enabled) {
            return;
        }
        findHeld(bookingId).filter(NausysReservation::isOption).ifPresent(option ->
            reservationService.record(bookingId, request("stornoOption", idOf(option), "STORNO")));
    }

    private Optional<NausysReservation> findOption(Long bookingId) {
        return enabled ? reservationService.findById(bookingId).filter(NausysReservation::isOption) : Optional.empty();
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

    private static Map<String, Object> infoRequest(Booking booking) {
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
                "yachtID", Long.valueOf(booking.getProduct().getExternalSource().getId())
        );
    }

    private static ResponseStatusException refused(String call, String reason) {
        logger.warn("Nausys refused {}: {}", call, reason);
        return new ResponseStatusException(HttpStatus.FAILED_DEPENDENCY, "Nausys refused " + call);
    }
}
