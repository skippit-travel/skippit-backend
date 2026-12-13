package com.skippit.nausys;

import com.skippit.provider.ImportRun;
import com.skippit.provider.ImportScopeKind;
import com.skippit.provider.ImportTrigger;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.SupplierCopy;
import com.skippit.provider.SupplierRecord;
import com.skippit.provider.SupplierRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

@Service
public class NausysDownload {
    static final String FLEET_RECORD = "YACHT";
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final Logger logger = LoggerFactory.getLogger(NausysDownload.class);
    private static final Set<String> PRIVATE_FIELDS = Set.of("username", "password", "credentials", "bankAccounts");

    record Endpoint(String scope, String listField, String recordKind, List<String> requiredIds, List<String> requiredDates) {}

    static final List<Endpoint> CATALOGUE = List.of(
            new Endpoint("countries", "countries", "COUNTRY", List.of("id"), List.of()),
            new Endpoint("regions", "regions", "REGION", List.of("id", "countryId"), List.of()),
            new Endpoint("locations", "locations", "LOCATION", List.of("id", "regionId"), List.of()),
            new Endpoint("charterCompanies", "companies", "COMPANY", List.of("id"), List.of()),
            new Endpoint("charterBases", "bases", "BASE", List.of("id", "locationId", "companyId"), List.of()),
            new Endpoint("seasons", "seasons", "SEASON", List.of("id", "charterCompanyId"), List.of("from", "to")),
            new Endpoint("sailTypes", "sailTypes", "SAIL_TYPE", List.of("id"), List.of()),
            new Endpoint("steeringTypes", "steeringTypes", "STEERING_TYPE", List.of("id"), List.of()),
            new Endpoint("yachtCategories", "categories", "YACHT_CATEGORY", List.of("id"), List.of()),
            new Endpoint("yachtBuilders", "builders", "YACHT_BUILDER", List.of("id"), List.of()),
            new Endpoint("yachtModels", "models", "YACHT_MODEL", List.of("id"), List.of()),
            new Endpoint("equipmentCategories", "equipmentCategories", "EQUIPMENT_CATEGORY", List.of("id"), List.of()),
            new Endpoint("equipment", "equipment", "EQUIPMENT", List.of("id"), List.of()),
            new Endpoint("services", "services", "SERVICE", List.of("id"), List.of())
    );

    private final NausysClient client;
    private final SupplierCopy copy;
    private final SupplierRecordRepository records;
    private final NausysRuns runs;

    public NausysDownload(NausysClient client, SupplierCopy copy, SupplierRecordRepository records, NausysRuns runs) {
        this.client = client;
        this.copy = copy;
        this.records = records;
        this.runs = runs;
    }

    public List<String> downloadAll(ProviderConnection connection, ImportTrigger trigger) {
        Long runId = runs.start(connection.getId(), ImportScopeKind.CATALOGUE, trigger, ImportRun.FULL_CATALOGUE);
        List<String> failures = new ArrayList<>();
        for (Endpoint endpoint : CATALOGUE) {
            catalogue(connection.getId(), runId, endpoint).ifPresent(failures::add);
        }
        for (SupplierRecord company : records.findAllByConnectionIdAndKindAndRetiredAtIsNullOrderById(connection.getId(), "COMPANY")) {
            fleet(connection.getId(), runId, company.getExternalKey()).ifPresent(failures::add);
        }
        runs.finish(runId, failures);
        return failures;
    }

    public List<String> downloadScope(ProviderConnection connection, ImportScopeKind kind, String scope) {
        Long runId = runs.start(connection.getId(), kind, ImportTrigger.MANUAL, scope);
        Optional<String> failure = kind == ImportScopeKind.FLEET
                ? fleet(connection.getId(), runId, scope)
                : CATALOGUE.stream().filter(endpoint -> endpoint.scope().equals(scope)).findFirst()
                        .flatMap(endpoint -> catalogue(connection.getId(), runId, endpoint));
        List<String> failures = failure.map(List::of).orElse(List.of());
        runs.finish(runId, failures);
        return failures;
    }

    private Optional<String> catalogue(Long connectionId, Long runId, Endpoint endpoint) {
        return stage(connectionId, runId, ImportScopeKind.CATALOGUE, endpoint.scope(), endpoint, null,
                () -> client.readCatalogue("/catalogue/v6/" + endpoint.scope()));
    }

    private Optional<String> fleet(Long connectionId, Long runId, String companyId) {
        Endpoint endpoint = new Endpoint(companyId, "yachts", FLEET_RECORD, List.of("id", "companyId"), List.of());
        return stage(connectionId, runId, ImportScopeKind.FLEET, companyId, endpoint, companyId,
                () -> client.readCatalogue("/catalogue/v6/yachts/{charterCompanyId}", Long.valueOf(companyId)));
    }

    private Optional<String> stage(Long connectionId, Long runId, ImportScopeKind kind, String scope, Endpoint endpoint, String company,
                                   Supplier<JsonNode> fetch) {
        copy.attempt(connectionId, kind, scope);
        LocalDateTime retrievedAt = LocalDateTime.now();
        String failure;
        try {
            Map<String, String> payloads = validate(fetch.get(), endpoint, company);
            if (copy.publish(connectionId, runId, kind, scope, endpoint.recordKind(), payloads, retrievedAt)) {
                return Optional.empty();
            }
            return Optional.of(kind + " " + scope + ": suspicious loss of records");
        }
        catch (InvalidAnswer e) {
            failure = e.getMessage();
        }
        catch (RuntimeException e) {
            logger.warn("Nausys {} {} could not be read", kind, scope, e);
            failure = "Nausys could not be reached: " + e.getClass().getSimpleName();
        }
        copy.fail(connectionId, kind, scope, failure);
        return Optional.of(kind + " " + scope + ": " + failure);
    }

    private static Map<String, String> validate(JsonNode answer, Endpoint endpoint, String company) {
        if (answer == null || !answer.isObject()) throw new InvalidAnswer("no answer");
        String status = answer.path("status").asString("");
        if (!"OK".equals(status)) {
            throw new InvalidAnswer("answered " + (status.isEmpty() ? "without a status" : status)
                    + (answer.has("errorCode") ? " (error " + answer.path("errorCode").asString() + ")" : ""));
        }
        JsonNode list = answer.path(endpoint.listField());
        if (!list.isArray()) throw new InvalidAnswer("answered without a " + endpoint.listField() + " list");
        Map<String, String> payloads = new LinkedHashMap<>();
        for (JsonNode item : list) {
            if (!item.isObject()) throw new InvalidAnswer("listed something that is not a record");
            for (String field : endpoint.requiredIds()) {
                if (!item.path(field).isIntegralNumber()) {
                    throw new InvalidAnswer("listed a record without a numeric " + field);
                }
            }
            for (String field : endpoint.requiredDates()) {
                if (parseDate(item.path(field).asString(null)) == null) {
                    throw new InvalidAnswer("listed a record without a valid " + field + " date");
                }
            }
            if (company != null && !company.equals(item.path("companyId").asString())) {
                throw new InvalidAnswer("listed yacht " + item.path("id").asString() + " of another company");
            }
            String key = item.path("id").asString();
            if (payloads.containsKey(key)) throw new InvalidAnswer("listed record " + key + " twice");
            ObjectNode kept = ((ObjectNode) item).deepCopy();
            kept.remove(PRIVATE_FIELDS);
            payloads.put(key, kept.toString());
        }
        return payloads;
    }

    static LocalDate parseDate(String text) {
        if (text == null) return null;
        try {
            return LocalDate.parse(text.length() > 10 ? text.substring(0, 10) : text, DATE);
        }
        catch (DateTimeParseException e) {
            return null;
        }
    }

    private static final class InvalidAnswer extends RuntimeException {
        InvalidAnswer(String message) {
            super(message);
        }
    }
}
