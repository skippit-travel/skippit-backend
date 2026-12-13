package com.skippit.nausys;

import com.skippit.booking.Booking;
import com.skippit.config.SkippitProperties;
import com.skippit.provider.*;
import com.skippit.user.User;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtSchedule;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class NausysBookingProvider implements BookingProvider {
    private static final String CURRENCY = "EUR";
    private static final List<String> LOOKUP_LISTS = List.of("reservations", "options", "stornos", "infos");

    private final NausysClient client;
    private final NausysReservationService reservations;
    private final ExternalRefRepository refs;
    private final SupplierRecordRepository records;
    private final JsonMapper jsonMapper;
    private final boolean enabled;

    public NausysBookingProvider(
            NausysClient client,
            NausysReservationService reservations,
            ExternalRefRepository refs,
            SupplierRecordRepository records,
            JsonMapper jsonMapper,
            SkippitProperties skippitProperties
    ) {
        this.client = client;
        this.reservations = reservations;
        this.refs = refs;
        this.records = records;
        this.jsonMapper = jsonMapper;
        this.enabled = skippitProperties.getNausys().getBookings().isEnabled();
    }

    private record Boat(long yachtId, long locationId, boolean canMakeBookingFixed, boolean needsOptionApproval) {}

    private record Terms(long yachtId, long locationId, BigDecimal clientPrice, BigDecimal agencyPrice, int guests) {}

    @Override
    public ProviderType type() {
        return ProviderType.NAUSYS;
    }

    @Override
    public boolean books(ProviderConnection connection) {
        return enabled && NausysCatalogue.ACCOUNT.equals(connection.getAccount());
    }

    @Override
    public Optional<SupplierQuote> quote(Yacht listing, YachtSchedule schedule, LocalDate from, LocalDate checkout, int guests) {
        Boat boat = boat(listing.getBookingConnection(), listing.getVessel().getId(), schedule.getBase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported"));
        JsonNode answer = quoteCall(() -> client.lookup("/yachtReservation/v6/freeYachts", Map.of(
                "periodFrom", NausysDownload.DATE.format(from),
                "periodTo", NausysDownload.DATE.format(checkout),
                "yachts", List.of(boat.yachtId()),
                "currency", CURRENCY,
                "extendedDataSet", "OBLIGATORY_SERVICES,PAYMENT_PLAN"
        ), JsonNode.class));
        if (answer == null || !"OK".equals(answer.path("status").asString())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "quote.unavailable");
        }
        JsonNode free = single(answer.path("freeYachts"));
        if (free == null
                || free.path("yachtId").asLong() != boat.yachtId()
                || !NausysDownload.DATE.format(from).equals(free.path("periodFrom").asString())
                || !NausysDownload.DATE.format(checkout).equals(free.path("periodTo").asString())
                || !"FREE".equals(free.path("status").asString())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "quote.taken");
        }
        if (free.path("locationFromId").asLong() != boat.locationId() || free.path("locationToId").asLong() != boat.locationId()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported");
        }
        JsonNode price = free.path("price");
        BigDecimal clientPrice = money(price.path("clientPrice"));
        BigDecimal listed = money(price.path("priceListPrice"));
        BigDecimal agencyPrice = money(free.path("totalPriceWithExtras"));
        if (!CURRENCY.equals(price.path("currency").asString()) || clientPrice == null || agencyPrice == null || clientPrice.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported");
        }
        BigDecimal listPrice = listed == null || listed.compareTo(clientPrice) < 0 ? clientPrice : listed;
        List<PriceBreakdown.Extra> payNow = new ArrayList<>();
        List<PriceBreakdown.Extra> included = new ArrayList<>();
        List<PriceBreakdown.Extra> atBase = new ArrayList<>();
        Map<String, String> names = serviceNames(listing.getBookingConnection());
        for (JsonNode extra : list(free.path("obligatoryExtras"))) {
            String name = names.getOrDefault(extra.path("serviceId").asString(), "Service " + extra.path("serviceId").asString());
            String type = extra.path("calculationType").asString();
            if ("INCLUDED_IN_PRICE".equals(type)) {
                included.add(new PriceBreakdown.Extra(name, null));
                continue;
            }
            BigDecimal total = money(extra.path("totalPrice"));
            if (total == null || !CURRENCY.equals(extra.path("currency").asString(CURRENCY))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported");
            }
            switch (type) {
                case "ADVANCE_PAYMENT" -> payNow.add(new PriceBreakdown.Extra(name, cents(total)));
                case "SEPARATE_PAYMENT" -> atBase.add(new PriceBreakdown.Extra(name, cents(total)));
                default -> throw new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported");
            }
        }
        BigDecimal deposit = money(price.path("depositAmount"));
        PriceBreakdown breakdown = new PriceBreakdown(
                cents(listPrice),
                Math.max(0, cents(listPrice) - cents(clientPrice)),
                cents(clientPrice),
                payNow,
                included,
                atBase,
                deposit == null || deposit.signum() == 0 ? null : cents(deposit),
                CURRENCY
        );
        int amount = breakdown.boatPrice() + breakdown.payNowTotal();
        if (cents(agencyPrice) > amount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "quote.unsupported");
        }
        ObjectNode terms = JsonNodeFactory.instance.objectNode();
        terms.put("yachtId", boat.yachtId());
        terms.put("locationId", boat.locationId());
        terms.put("clientPrice", clientPrice.toPlainString());
        terms.put("agencyPrice", agencyPrice.toPlainString());
        terms.put("guests", guests);
        terms.set("paymentPlans", free.path("paymentPlans").isMissingNode() ? JsonNodeFactory.instance.arrayNode() : free.path("paymentPlans"));
        return Optional.of(new SupplierQuote(breakdown, amount, terms.toString()));
    }

    @Override
    public SupplierReply hold(Booking booking) {
        Boat boat = requireBoat(booking);
        Terms terms = terms(booking);
        Optional<NausysReservation> known = reservations.findById(booking.getId());
        JsonNode info = null;
        if (known.isPresent()) {
            SupplierReply current = lookup(booking);
            if (current.status() != SupplierStatus.UNCONFIRMED) return current;
            info = known.get().getNausysId() == null ? null : findIn("infos", known.get().getNausysId());
        }
        if (info == null) {
            info = write("createInfo/", infoRequest(booking, boat, terms));
            requireStatus(info, "INFO");
            reservations.record(booking.getId(), info);
            verify(booking, boat, terms, info, true);
        }
        JsonNode option = write("createOption", Map.of(
                "id", info.path("id").asLong(),
                "uuid", info.path("uuid").asString(),
                "createWaitingOption", "false"));
        requireStatus(option, NausysReservation.OPTION);
        NausysReservation recorded = reservations.record(booking.getId(), option);
        verify(booking, boat, terms, option, false);
        return reply(recorded, boat);
    }

    @Override
    public SupplierReply confirm(Booking booking) {
        Boat boat = requireBoat(booking);
        SupplierReply current = lookup(booking);
        if (current.status() == SupplierStatus.CONFIRMED) return current;
        if (current.status() != SupplierStatus.HELD || !current.canConfirm()) return current;
        NausysReservation option = reservations.findById(booking.getId()).orElseThrow();
        JsonNode fixed = write("createBooking", Map.of("id", option.getNausysId(), "uuid", option.getUuid()));
        requireStatus(fixed, NausysReservation.RESERVATION);
        verify(booking, boat, terms(booking), fixed, false);
        return reply(reservations.record(booking.getId(), fixed), boat);
    }

    @Override
    public SupplierReply release(Booking booking) {
        Boat boat = requireBoat(booking);
        SupplierReply current = find(booking, boat, false);
        if (!current.holds()) return current;
        NausysReservation option = reservations.findById(booking.getId()).orElseThrow();
        JsonNode released = write("stornoOption", Map.of("id", option.getNausysId(), "uuid", option.getUuid()));
        requireStatus(released, "STORNO");
        return reply(reservations.record(booking.getId(), released), boat);
    }

    @Override
    public SupplierReply lookup(Booking booking) {
        return find(booking, requireBoat(booking), true);
    }

    private SupplierReply find(Booking booking, Boat boat, boolean verified) {
        Optional<NausysReservation> known = reservations.findById(booking.getId());
        if (known.isEmpty() || known.get().getNausysId() == null) {
            return new SupplierReply(SupplierStatus.UNCONFIRMED, null, null, boat.canMakeBookingFixed(), "Nothing was placed with the supplier yet");
        }
        for (String list : LOOKUP_LISTS) {
            JsonNode found = findIn(list, known.get().getNausysId());
            if (found != null) {
                if (verified) verify(booking, boat, terms(booking), found, false);
                NausysReservation recorded = reservations.record(booking.getId(), found);
                SupplierReply reply = reply(recorded, boat);
                return new SupplierReply(reply.status(), reply.reference(), reply.deadline(), reply.canConfirm(), "Found in " + list + ": " + reply.evidence());
            }
        }
        return new SupplierReply(SupplierStatus.UNCONFIRMED, known.get().getNausysId().toString(), null, boat.canMakeBookingFixed(),
                "Reservation " + known.get().getNausysId() + " is in none of the reservations, options, stornos or infos");
    }

    @Override
    public Map<Long, SupplierState> states(Collection<Long> bookingIds) {
        return reservations.findAllById(bookingIds).stream()
                .collect(Collectors.toMap(NausysReservation::getBookingId, NausysReservation::state));
    }

    private JsonNode findIn(String list, Long nausysId) {
        Map<String, Object> request = new HashMap<>();
        request.put("reservations", List.of(nausysId));
        if ("options".equals(list)) request.put("includeWaitingOptions", true);
        JsonNode answer = unknownOnFailure(() -> client.lookup("/yachtReservation/v6/" + list, request, JsonNode.class));
        if (answer == null || !"OK".equals(answer.path("status").asString()) || !answer.path("reservations").isArray()) {
            throw SupplierException.unknown("Nausys answered " + list + " with " + (answer == null ? "nothing" : answer.path("status").asString("no status")));
        }
        for (JsonNode reservation : answer.path("reservations")) {
            if (reservation.path("id").asLong() == nausysId) return reservation;
        }
        return null;
    }

    private JsonNode write(String path, Map<String, ?> body) {
        JsonNode answer = unknownOnFailure(() -> {
            try {
                return client.write("/booking/v6/" + path, body, JsonNode.class);
            }
            catch (HttpClientErrorException e) {
                if (e.getStatusCode().value() == 408 || e.getStatusCode().value() == 429) throw e;
                throw SupplierException.refused("Nausys refused " + path + " with HTTP " + e.getStatusCode().value());
            }
        });
        if (answer == null) throw SupplierException.unknown("Nausys gave no answer to " + path);
        return answer;
    }

    private static void requireStatus(JsonNode answer, String expected) {
        if (!"OK".equals(answer.path("status").asString())) {
            throw SupplierException.refused("Nausys answered " + answer.path("status").asString("without a status")
                    + (answer.has("errorCode") ? " (error " + answer.path("errorCode").asString() + ")" : ""));
        }
        if (!expected.equals(answer.path("reservationStatus").asString()) || !answer.path("id").isIntegralNumber() || answer.path("uuid").asString("").isEmpty()) {
            throw SupplierException.refused("Nausys answered " + answer.path("reservationStatus").asString("without a status") + " instead of " + expected);
        }
    }

    private static void verify(Booking booking, Boat boat, Terms terms, JsonNode reservation, boolean checkPrice) {
        List<String> differences = new ArrayList<>();
        if (reservation.has("yachtId") && reservation.path("yachtId").asLong() != boat.yachtId()) differences.add("another yacht");
        if (!startsWith(reservation.path("periodFrom").asString(null), NausysDownload.DATE.format(booking.getFrom()))
                || !startsWith(reservation.path("periodTo").asString(null), NausysDownload.DATE.format(booking.getTo()))) {
            differences.add("other dates " + reservation.path("periodFrom").asString() + " - " + reservation.path("periodTo").asString());
        }
        for (String location : List.of("locationFromId", "locationToId")) {
            if (reservation.has(location) && reservation.path(location).asLong() != boat.locationId()) differences.add("another " + location);
        }
        if (reservation.has("numberOfGuests") && terms != null && reservation.path("numberOfGuests").asInt() != terms.guests()) {
            differences.add("other guests");
        }
        if (checkPrice && terms != null) {
            BigDecimal client = money(reservation.path("clientPrice"));
            BigDecimal agency = money(reservation.path("agencyPrice"));
            String currency = reservation.path("currency").asString(CURRENCY);
            if (!CURRENCY.equals(currency) || client == null || client.compareTo(terms.clientPrice()) != 0
                    || agency == null || agency.compareTo(terms.agencyPrice()) > 0) {
                differences.add("other money: client %s, agency %s %s".formatted(client, agency, currency));
            }
        }
        if (!differences.isEmpty()) {
            throw SupplierException.refused("Reservation " + reservation.path("id").asString() + " differs from the trip: " + String.join(", ", differences));
        }
    }

    private SupplierReply reply(NausysReservation reservation, Boat boat) {
        SupplierStatus status = switch (Objects.requireNonNullElse(reservation.getReservationStatus(), "")) {
            case NausysReservation.OPTION -> Boolean.FALSE.equals(reservation.getApproved())
                    || boat.needsOptionApproval() && reservation.getApproved() == null ? SupplierStatus.NEEDS_APPROVAL : SupplierStatus.HELD;
            case NausysReservation.RESERVATION -> SupplierStatus.CONFIRMED;
            case "STORNO" -> SupplierStatus.RELEASED;
            default -> SupplierStatus.UNCONFIRMED;
        };
        LocalDateTime deadline = NausysOccupancy.dateTime(reservation.getOptionTill());
        return new SupplierReply(status, String.valueOf(reservation.getNausysId()), status.equals(SupplierStatus.UNCONFIRMED) ? null : deadline,
                boat.canMakeBookingFixed(),
                "%s %s%s".formatted(reservation.getReservationStatus(), reservation.getNausysId(),
                        reservation.getOptionTill() == null ? "" : " until " + reservation.getOptionTill()));
    }

    private Boat requireBoat(Booking booking) {
        return boat(booking.getBookingConnection(), booking.getVessel().getId(), booking.getBase())
                .orElseThrow(() -> SupplierException.refused("The supplier does not know this boat or base"));
    }

    private Optional<Boat> boat(ProviderConnection connection, Long vesselId, OperatorBase base) {
        if (connection == null || base == null || !NausysCatalogue.ACCOUNT.equals(connection.getAccount())) return Optional.empty();
        Optional<ExternalRef> vessel = refs.findByConnectionIdAndVesselId(connection.getId(), vesselId);
        Optional<ExternalRef> baseRef = refs.findFirstByConnectionIdAndKindAndBaseId(connection.getId(), ExternalRefKind.BASE, base.getId());
        if (vessel.isEmpty() || baseRef.isEmpty()) return Optional.empty();
        Optional<JsonNode> yacht = record(connection.getId(), NausysDownload.FLEET_RECORD, vessel.get().getScope(), vessel.get().getExternalKey());
        Optional<JsonNode> baseRecord = record(connection.getId(), "BASE", "charterBases", baseRef.get().getExternalKey());
        if (yacht.isEmpty() || baseRecord.isEmpty()) return Optional.empty();
        return Optional.of(new Boat(
                Long.parseLong(vessel.get().getExternalKey()),
                baseRecord.get().path("locationId").asLong(),
                yacht.get().path("canMakeBookingFixed").asBoolean(false),
                yacht.get().path("needsOptionApproval").asBoolean(true)
        ));
    }

    private Optional<JsonNode> record(Long connectionId, String kind, String scope, String key) {
        return records.findAllByConnectionIdAndKindAndScope(connectionId, kind, scope).stream()
                .filter(record -> record.getExternalKey().equals(key) && record.isCurrent())
                .findFirst()
                .map(record -> jsonMapper.readTree(record.getPayload()));
    }

    private Map<String, String> serviceNames(ProviderConnection connection) {
        return records.findAllByConnectionIdAndKindAndScope(connection.getId(), "SERVICE", "services").stream()
                .collect(Collectors.toMap(SupplierRecord::getExternalKey,
                        record -> NausysApply.international(jsonMapper.readTree(record.getPayload()).path("name")), (first, second) -> first));
    }

    private Terms terms(Booking booking) {
        if (booking.getQuote() == null || booking.getQuote().getSupplierTerms() == null) return null;
        JsonNode terms = jsonMapper.readTree(booking.getQuote().getSupplierTerms());
        return new Terms(
                terms.path("yachtId").asLong(),
                terms.path("locationId").asLong(),
                new BigDecimal(terms.path("clientPrice").asString()),
                new BigDecimal(terms.path("agencyPrice").asString()),
                terms.path("guests").asInt()
        );
    }

    private static Map<String, Object> infoRequest(Booking booking, Boat boat, Terms terms) {
        if (terms == null) throw SupplierException.refused("The booking has no live supplier quote to hold");
        User customer = booking.getUser();
        return Map.of(
                "client", Map.of(
                        "name", Objects.requireNonNullElse(customer.getUserDetails().getFirstName(), ""),
                        "surname", Objects.requireNonNullElse(customer.getUserDetails().getLastName(), ""),
                        "company", "false",
                        "email", customer.getCredentials().findContactEmail().orElse("")
                ),
                "periodFrom", NausysDownload.DATE.format(booking.getFrom()),
                "periodTo", NausysDownload.DATE.format(booking.getTo()),
                "yachtID", boat.yachtId(),
                "numberOfGuests", booking.getGuests(),
                "paymentCurrency", CURRENCY,
                "displayCurrency", CURRENCY
        );
    }

    private static JsonNode single(JsonNode list) {
        return list.isArray() && list.size() == 1 ? list.get(0) : null;
    }

    private static List<JsonNode> list(JsonNode node) {
        List<JsonNode> items = new ArrayList<>();
        if (node.isArray()) node.forEach(items::add);
        else if (node.isObject()) items.add(node);
        return items;
    }

    private static BigDecimal money(JsonNode node) {
        if (node.isNumber()) return node.decimalValue();
        if (!node.isString() || node.asString().isBlank()) return null;
        try {
            return new BigDecimal(node.asString().trim());
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static int cents(BigDecimal amount) {
        return amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    private static boolean startsWith(String text, String prefix) {
        return text != null && text.startsWith(prefix);
    }

    private static <T> T quoteCall(Supplier<T> call) {
        try {
            return call.get();
        }
        catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "quote.unavailable");
        }
    }

    private static <T> T unknownOnFailure(Supplier<T> call) {
        try {
            return call.get();
        }
        catch (RestClientException e) {
            throw SupplierException.unknown("Nausys could not be reached: " + e.getClass().getSimpleName());
        }
    }
}
