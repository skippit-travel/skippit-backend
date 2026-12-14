package com.skippit.nausys;

import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Trip;
import com.skippit.provider.CatalogueProvider.Occupancy;
import com.skippit.provider.ImportScope;
import com.skippit.provider.ImportScopeKind;
import com.skippit.provider.ImportScopeRepository;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.SupplierCopy;
import com.skippit.yacht.VesselOccupancyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NausysOccupancy {
    private static final Logger logger = LoggerFactory.getLogger(NausysOccupancy.class);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm[:ss]");

    private final NausysClient client;
    private final SupplierCopy copy;
    private final NausysOccupancyStore store;
    private final ImportScopeRepository scopes;
    private final VesselOccupancyRepository occupancies;
    private final Duration staleAfter;

    public NausysOccupancy(
            NausysClient client,
            SupplierCopy copy,
            NausysOccupancyStore store,
            ImportScopeRepository scopes,
            VesselOccupancyRepository occupancies,
            @Value("${skippit.nausys.reservations.stale-after}") Duration staleAfter
    ) {
        this.client = client;
        this.copy = copy;
        this.store = store;
        this.scopes = scopes;
        this.occupancies = occupancies;
        this.staleAfter = staleAfter;
    }

    public record Row(String externalId, String yachtId, LocalDate from, LocalDate to, LocalTime checkInTime, LocalTime checkOutTime,
                      String kind, LocalDateTime optionExpiresAt) {}

    public List<String> refresh(ProviderConnection connection) {
        LocalDateTime startedAt = LocalDateTime.now();
        List<String> failures = new ArrayList<>();
        var years = relevantScopes(connection.getId(), null, null);
        if (years.isEmpty()) return List.of();
        years.keySet().forEach(scope -> refreshScope(connection, scope).ifPresent(failures::add));
        store.recordRead(connection.getId(), startedAt, failures);
        return failures;
    }

    public Optional<String> refreshScope(ProviderConnection connection, String scope) {
        String[] parts = scope.split("/");
        copy.attempt(connection.getId(), ImportScopeKind.OCCUPANCY, scope);
        String failure;
        try {
            if (parts.length != 2) throw new IllegalArgumentException("An occupancy scope is company/year");
            List<Row> rows = parse(client.readCatalogue("/yachtReservation/v6/occupancy/{companyId}/{year}", Long.valueOf(parts[0]), Integer.valueOf(parts[1])));
            store.replace(connection.getId(), parts[0], scope, rows, LocalDateTime.now());
            copy.succeed(connection.getId(), ImportScopeKind.OCCUPANCY, scope, rows.size());
            return Optional.empty();
        }
        catch (InvalidOccupancy | IllegalArgumentException e) {
            failure = e.getMessage();
        }
        catch (RuntimeException e) {
            logger.warn("Nausys occupancy {} could not be read", scope, e);
            failure = "Nausys could not be reached: " + e.getClass().getSimpleName();
        }
        copy.fail(connection.getId(), ImportScopeKind.OCCUPANCY, scope, failure);
        return Optional.of("occupancy " + scope + ": " + failure);
    }

    public Occupancy coverage(Long connectionId, Trip trip, Long vesselId) {
        LocalDateTime freshSince = LocalDateTime.now().minus(staleAfter);
        Set<String> fresh = scopes.findAllByConnectionIdAndKind(connectionId, ImportScopeKind.OCCUPANCY).stream()
                .filter(scope -> scope.getLastSuccessAt() != null && scope.getLastSuccessAt().isAfter(freshSince))
                .map(ImportScope::getScope)
                .collect(Collectors.toSet());
        var relevant = relevantScopes(connectionId, trip, vesselId);
        Map<Long, Set<Integer>> staleYears = new HashMap<>();
        relevant.forEach((scope, years) -> {
            if (!fresh.contains(scope)) {
                for (var year : years) {
                    staleYears.computeIfAbsent(year.vesselId(), key -> new HashSet<>()).add(year.year());
                }
            }
        });
        return new Occupancy(relevant.keySet(), staleYears);
    }

    private Map<String, List<VesselOccupancyRepository.ScheduledYear>> relevantScopes(Long connectionId, Trip trip, Long vesselId) {
        LocalDate firstNight = trip == null ? DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS) : trip.from();
        LocalDate checkout = trip == null ? null : trip.checkout();
        return occupancies.findScheduledYears(connectionId, firstNight, checkout, vesselId).stream()
                .collect(Collectors.groupingBy(year -> year.company() + "/" + year.year(), TreeMap::new, Collectors.toList()));
    }

    private static List<Row> parse(JsonNode answer) {
        if (answer == null || !answer.isObject()) throw new InvalidOccupancy("no answer");
        if (answer.has("errorCode") || answer.has("status") && !"OK".equals(answer.path("status").asString())) {
            throw new InvalidOccupancy("answered " + answer.path("status").asString("") + " " + answer.path("errorCode").asString(""));
        }
        JsonNode list = answer.path("reservations");
        if (!list.isArray()) throw new InvalidOccupancy("answered without a reservations list");
        List<Row> rows = new ArrayList<>();
        for (JsonNode item : list) {
            LocalDate from = NausysDownload.parseDate(item.path("periodFrom").asString(null));
            LocalDate to = NausysDownload.parseDate(item.path("periodTo").asString(null));
            if (!item.path("id").isIntegralNumber() || !item.path("yachtId").isIntegralNumber() || from == null || to == null || to.isBefore(from)) {
                throw new InvalidOccupancy("listed a reservation without id, yacht or valid period");
            }
            rows.add(new Row(
                    item.path("id").asString(),
                    item.path("yachtId").asString(),
                    from,
                    to,
                    time(item.path("checkInTime").asString(null)),
                    time(item.path("checkOutTime").asString(null)),
                    item.path("reservationType").asString("RESERVATION"),
                    dateTime(item.path("optionValidTill").asString(null))
            ));
        }
        return rows;
    }

    private static LocalTime time(String text) {
        if (text == null) return null;
        try {
            return LocalTime.parse(text);
        }
        catch (DateTimeParseException e) {
            return null;
        }
    }

    static LocalDateTime dateTime(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME);
        }
        catch (DateTimeParseException e) {
            LocalDate date = NausysDownload.parseDate(text);
            return date == null ? null : date.atTime(LocalTime.MAX);
        }
    }

    private static final class InvalidOccupancy extends RuntimeException {
        InvalidOccupancy(String message) {
            super(message);
        }
    }
}
