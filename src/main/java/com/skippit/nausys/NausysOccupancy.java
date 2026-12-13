package com.skippit.nausys;

import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.provider.ExternalRef;
import com.skippit.provider.ExternalRefKind;
import com.skippit.provider.ExternalRefRepository;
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
    private final ExternalRefRepository refs;
    private final VesselOccupancyRepository occupancies;
    private final Duration staleAfter;

    public NausysOccupancy(
            NausysClient client,
            SupplierCopy copy,
            NausysOccupancyStore store,
            ImportScopeRepository scopes,
            ExternalRefRepository refs,
            VesselOccupancyRepository occupancies,
            @Value("${skippit.nausys.reservations.stale-after}") Duration staleAfter
    ) {
        this.client = client;
        this.copy = copy;
        this.store = store;
        this.scopes = scopes;
        this.refs = refs;
        this.occupancies = occupancies;
        this.staleAfter = staleAfter;
    }

    public record Row(String externalId, String yachtId, LocalDate from, LocalDate to, LocalTime checkInTime, LocalTime checkOutTime,
                      String kind, LocalDateTime optionExpiresAt) {}

    public List<String> refresh(ProviderConnection connection) {
        LocalDateTime startedAt = LocalDateTime.now();
        List<String> failures = new ArrayList<>();
        relevantScopes(connection.getId()).forEach(scope -> refreshScope(connection, scope).ifPresent(failures::add));
        store.recordRead(connection.getId(), failures.isEmpty() ? startedAt : null);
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

    public Set<Long> staleVessels(Long connectionId) {
        LocalDateTime freshSince = LocalDateTime.now().minus(staleAfter);
        Map<String, ImportScope> known = scopes.findAllByConnectionIdAndKind(connectionId, ImportScopeKind.OCCUPANCY).stream()
                .collect(Collectors.toMap(ImportScope::getScope, scope -> scope));
        Set<String> staleCompanies = relevantScopes(connectionId).stream()
                .filter(scope -> Optional.ofNullable(known.get(scope)).map(ImportScope::getLastSuccessAt).filter(at -> at.isAfter(freshSince)).isEmpty())
                .map(scope -> scope.substring(0, scope.indexOf('/')))
                .collect(Collectors.toSet());
        if (staleCompanies.isEmpty()) return Set.of();
        return refs.findAllByConnectionIdAndKind(connectionId, ExternalRefKind.VESSEL).stream()
                .filter(ref -> staleCompanies.contains(ref.getScope()))
                .map(ref -> ref.getVessel().getId())
                .collect(Collectors.toSet());
    }

    private List<String> relevantScopes(Long connectionId) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        Map<String, Integer> lastYear = new TreeMap<>();
        for (ExternalRef ref : refs.findAllByConnectionIdAndKind(connectionId, ExternalRefKind.VESSEL)) {
            lastYear.merge(ref.getScope(), today.getYear(), Math::max);
        }
        for (Object[] row : occupancies.findLastScheduledDays(connectionId)) {
            LocalDate last = (LocalDate) row[1];
            if (last != null && lastYear.containsKey((String) row[0])) {
                lastYear.merge((String) row[0], last.getYear(), Math::max);
            }
        }
        List<String> relevant = new ArrayList<>();
        lastYear.forEach((company, until) -> {
            int last = today.getMonthValue() == 12 ? Math.max(until, today.getYear() + 1) : until;
            for (int year = today.getYear(); year <= last; year++) {
                relevant.add(company + "/" + year);
            }
        });
        return relevant;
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
