package com.skippit.nausys;

import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.nausys.dto.*;
import com.skippit.provider.*;
import com.skippit.yacht.CharterType;
import com.skippit.yacht.Equipment;
import com.skippit.yacht.SailType;
import com.skippit.yacht.SteeringType;
import com.skippit.yacht.VesselEquipment;
import com.skippit.yacht.YachtImage;
import com.skippit.yacht.YachtModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
@Transactional
public class NausysApply {
    private final JsonMapper jsonMapper;
    private final SupplierRecordRepository records;
    private final ImportScopeRepository scopes;
    private final ProviderConnectionRepository connections;
    private final ExternalRefRepository refs;
    private final OperatorBaseRepository bases;
    private final SupplierGeography geography;
    private final CatalogueSyncService dictionaries;
    private final NausysMappings mappings;
    private final YachtImporter importer;

    public NausysApply(
            JsonMapper jsonMapper,
            SupplierRecordRepository records,
            ImportScopeRepository scopes,
            ProviderConnectionRepository connections,
            ExternalRefRepository refs,
            OperatorBaseRepository bases,
            SupplierGeography geography,
            CatalogueSyncService dictionaries,
            NausysMappings mappings,
            YachtImporter importer
    ) {
        this.jsonMapper = jsonMapper;
        this.records = records;
        this.scopes = scopes;
        this.connections = connections;
        this.refs = refs;
        this.bases = bases;
        this.geography = geography;
        this.dictionaries = dictionaries;
        this.mappings = mappings;
        this.importer = importer;
    }

    private record Dictionaries(
            Map<Long, YachtModel> models,
            Map<Long, SailType> sailTypes,
            Map<Long, SteeringType> steeringTypes,
            Map<Long, Equipment> equipment
    ) {}

    public List<ImportRun> apply(Long connectionId, ImportRequest request) {
        ProviderConnection connection = connections.findById(connectionId).orElseThrow();
        List<ImportRun> runs = new ArrayList<>();
        for (Fleet fleet : fleets(connection)) {
            runs.add(importer.apply(connection, request, fleet.scope(), fleet.yachts(), true));
            fleet.fleetScope().ifPresent(scope -> scope.setOutcomes(fleet.outcomes()));
        }
        return runs;
    }

    public Map<String, List<SuppliedYacht>> supply(Long connectionId) {
        Map<String, List<SuppliedYacht>> supplied = new LinkedHashMap<>();
        fleets(connections.findById(connectionId).orElseThrow()).forEach(fleet -> supplied.put(fleet.scope(), fleet.yachts()));
        return supplied;
    }

    private record Fleet(String scope, List<SuppliedYacht> yachts, Map<String, Integer> outcomes, Optional<ImportScope> fleetScope) {}

    private List<Fleet> fleets(ProviderConnection connection) {
        Long connectionId = connection.getId();
        applyDictionaries(connectionId);
        Dictionaries found = new Dictionaries(
                mappings.find(NausysMappings.YACHT_MODEL),
                mappings.find(NausysMappings.SAIL_TYPE),
                mappings.find(NausysMappings.STEERING_TYPE),
                mappings.find(NausysMappings.EQUIPMENT)
        );

        Map<String, JsonNode> companies = current(connectionId, "COMPANY");
        Map<String, JsonNode> baseRecords = current(connectionId, "BASE");
        Map<String, List<SupplierRecord>> fleets = records.findAllByConnectionIdAndKindAndRetiredAtIsNullOrderById(connectionId, NausysDownload.FLEET_RECORD).stream()
                .collect(Collectors.groupingBy(SupplierRecord::getScope, LinkedHashMap::new, Collectors.toList()));
        Map<String, NAUSYS_RestYacht> yachts = new HashMap<>();
        fleets.values().forEach(fleet -> fleet.forEach(record -> yacht(record).ifPresent(yacht -> yachts.put(record.getExternalKey(), yacht))));

        Map<String, SuppliedYacht.Operator> operators = new HashMap<>();
        companies.forEach((key, company) -> operators.put(key, new SuppliedYacht.Operator(
                key, text(company, "name"), text(company, "phone"), text(company, "email"))));

        Map<String, SupplierGeography.Resolved> places = geography.resolve(
                connection,
                current(connectionId, "COUNTRY").entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> new SupplierGeography.SuppliedCountry(
                        entry.getKey(), international(entry.getValue().path("name")), text(entry.getValue(), "code2"), text(entry.getValue(), "code")))),
                current(connectionId, "REGION").entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> new SupplierGeography.SuppliedRegion(
                        entry.getKey(), international(entry.getValue().path("name")), entry.getValue().path("countryId").asString()))),
                usedLocations(connectionId, baseRecords, companies.keySet()),
                affectedListings(baseRecords, yachts)
        );

        Map<Long, NausysYachtTerms.Base> terms = new HashMap<>();
        baseRecords.forEach((key, base) -> {
            String company = base.path("companyId").asString();
            if (!companies.containsKey(company)) return;
            OperatorBase entity = operatorBase(connection, key, base, importer.operator(connection, operators.get(company)), places);
            terms.put(Long.valueOf(key), new NausysYachtTerms.Base(
                    Long.parseLong(key),
                    Long.parseLong(company),
                    base.path("locationId").asLong(),
                    entity,
                    entity.getCheckInTime(),
                    entity.getCheckOutTime(),
                    base.path("disabled").asBoolean(false),
                    NausysDownload.parseDate(text(base, "disabledDate")),
                    NausysDownload.parseDate(text(base, "openBaseDate")),
                    NausysDownload.parseDate(text(base, "closedBaseDate"))
            ));
        });
        Map<Long, NausysYachtTerms.Season> seasons = new HashMap<>();
        current(connectionId, "SEASON").forEach((key, season) -> seasons.put(Long.valueOf(key), new NausysYachtTerms.Season(
                Long.parseLong(key),
                season.path("charterCompanyId").asLong(),
                NausysDownload.parseDate(text(season, "from")),
                NausysDownload.parseDate(text(season, "to")),
                ids(season.path("locationsId"))
        )));
        Map<Long, SupplierGeography.Resolved> placesByLocation = places.entrySet().stream()
                .collect(Collectors.toMap(entry -> Long.valueOf(entry.getKey()), Map.Entry::getValue));
        NausysYachtTerms.Context context = new NausysYachtTerms.Context(terms, seasons, placesByLocation, DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        List<Fleet> fleetsFound = new ArrayList<>();
        Set<String> scopesWithListings = refs.findAllByConnectionIdAndKind(connectionId, ExternalRefKind.VESSEL).stream()
                .map(ExternalRef::getScope)
                .collect(Collectors.toCollection(TreeSet::new));
        scopesWithListings.addAll(fleets.keySet());
        for (String company : scopesWithListings) {
            Optional<ImportScope> fleetScope = scopes.findByConnectionIdAndKindAndScope(connectionId, ImportScopeKind.FLEET, company);
            if (companies.containsKey(company) && fleetScope.map(ImportScope::getLastSuccessAt).isEmpty()) continue;
            Map<String, Integer> outcomes = new TreeMap<>();
            List<SuppliedYacht> supplied = new ArrayList<>();
            if (companies.containsKey(company)) {
                for (SupplierRecord record : fleets.getOrDefault(company, List.of())) {
                    NAUSYS_RestYacht yacht = yachts.get(record.getExternalKey());
                    if (yacht == null) {
                        outcome(record, outcomes, NausysYachtTerms.Outcome.MALFORMED.name(), "the yacht record could not be read");
                        continue;
                    }
                    NausysYachtTerms.Terms resolved = NausysYachtTerms.resolve(yacht, context);
                    outcome(record, outcomes, resolved.outcome().name(), resolved.detail());
                    supplied.add(toSupplied(yacht, operators.get(company), found, resolved));
                }
            }
            fleetsFound.add(new Fleet(company, supplied, outcomes, fleetScope));
        }
        return fleetsFound;
    }

    private void applyDictionaries(Long connectionId) {
        dictionaries.syncSailTypes(dtos(connectionId, "SAIL_TYPE", NAUSYS_RestSailType.class));
        dictionaries.syncSteeringTypes(dtos(connectionId, "STEERING_TYPE", NAUSYS_RestSteeringType.class));
        dictionaries.syncYachtCategories(dtos(connectionId, "YACHT_CATEGORY", NAUSYS_RestYachtCategory.class));
        dictionaries.syncYachtBuilders(dtos(connectionId, "YACHT_BUILDER", NAUSYS_RestYachtBuilder.class));
        dictionaries.syncYachtModels(dtos(connectionId, "YACHT_MODEL", NAUSYS_RestYachtModel.class));
        dictionaries.syncEquipmentCategories(dtos(connectionId, "EQUIPMENT_CATEGORY", NAUSYS_RestEquipmentCategory.class));
        dictionaries.syncEquipment(dtos(connectionId, "EQUIPMENT", NAUSYS_RestEquipment.class));
    }

    private <T> List<T> dtos(Long connectionId, String kind, Class<T> type) {
        return current(connectionId, kind).values().stream().map(node -> jsonMapper.treeToValue(node, type)).toList();
    }

    private Map<String, JsonNode> current(Long connectionId, String kind) {
        Map<String, JsonNode> found = new LinkedHashMap<>();
        records.findAllByConnectionIdAndKindAndRetiredAtIsNullOrderById(connectionId, kind)
                .forEach(record -> found.put(record.getExternalKey(), jsonMapper.readTree(record.getPayload())));
        return found;
    }

    private Optional<NAUSYS_RestYacht> yacht(SupplierRecord record) {
        try {
            return Optional.of(jsonMapper.readValue(record.getPayload(), NAUSYS_RestYacht.class));
        }
        catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private List<SupplierGeography.SuppliedLocation> usedLocations(Long connectionId, Map<String, JsonNode> baseRecords, Set<String> companies) {
        Set<String> used = baseRecords.values().stream()
                .filter(base -> companies.contains(base.path("companyId").asString()))
                .map(base -> base.path("locationId").asString())
                .collect(Collectors.toSet());
        Map<String, JsonNode> locations = current(connectionId, "LOCATION");
        List<SupplierGeography.SuppliedLocation> supplied = new ArrayList<>();
        for (String key : new TreeSet<>(used)) {
            JsonNode location = locations.get(key);
            supplied.add(location == null
                    ? new SupplierGeography.SuppliedLocation(key, "Location " + key, null, null, null)
                    : new SupplierGeography.SuppliedLocation(
                            key,
                            international(location.path("name")),
                            location.path("regionId").asString(),
                            location.path("lat").isNumber() ? location.path("lat").asDouble() : null,
                            location.path("lon").isNumber() ? location.path("lon").asDouble() : null));
        }
        return supplied;
    }

    private static Map<String, List<String>> affectedListings(Map<String, JsonNode> baseRecords, Map<String, NAUSYS_RestYacht> yachts) {
        Map<String, Set<String>> affected = new HashMap<>();
        BiFunction<Long, Long, String> locationOf = (baseId, locationId) -> locationId != null ? locationId.toString()
                : baseId == null || !baseRecords.containsKey(baseId.toString()) ? null
                : baseRecords.get(baseId.toString()).path("locationId").asString();
        for (NAUSYS_RestYacht yacht : yachts.values()) {
            String label = Objects.requireNonNullElse(yacht.getName(), "Yacht") + " (" + yacht.getId() + ")";
            Consumer<String> add = location -> {
                if (location != null) affected.computeIfAbsent(location, key -> new TreeSet<>()).add(label);
            };
            add.accept(locationOf.apply(yacht.getBaseId(), null));
            Objects.requireNonNullElse(yacht.getSeasonSpecificData(), List.<NAUSYS_RestYachtSeason>of())
                    .forEach(season -> add.accept(locationOf.apply(season.getBaseId(), season.getLocationId())));
        }
        return affected.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> List.copyOf(entry.getValue())));
    }

    private OperatorBase operatorBase(ProviderConnection connection, String key, JsonNode base, com.skippit.yacht.Operator operator,
                                      Map<String, SupplierGeography.Resolved> places) {
        Optional<ExternalRef> known = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.BASE, "", key);
        OperatorBase entity = known.map(ExternalRef::getBase).orElseGet(() -> OperatorBase.builder().status(Status.ACTIVE).build());
        SupplierGeography.Resolved place = places.get(base.path("locationId").asString());
        entity.setOperator(operator);
        entity.setPlace(place == null ? null : place.point());
        entity.setCheckInTime(time(text(base, "checkInTime")));
        entity.setCheckOutTime(time(text(base, "checkOutTime")));
        entity.setLatitude(base.path("lat").isNumber() ? base.path("lat").asDouble() : null);
        entity.setLongitude(base.path("lon").isNumber() ? base.path("lon").asDouble() : null);
        JsonNode note = base.path("returnToBaseNote");
        entity.setReturnNote(note.isObject() ? TransformTranslation.fromNausys(jsonMapper.treeToValue(note, NAUSYS_RestInternationalText.class)) : null);
        OperatorBase saved = bases.save(entity);
        if (known.isEmpty()) {
            refs.save(ExternalRef.builder()
                    .status(Status.ACTIVE)
                    .connection(connection)
                    .kind(ExternalRefKind.BASE)
                    .scope("")
                    .externalKey(key)
                    .base(saved)
                    .build());
        }
        return saved;
    }

    private static void outcome(SupplierRecord record, Map<String, Integer> outcomes, String outcome, String detail) {
        record.setOutcome(outcome);
        record.setOutcomeDetail(detail);
        outcomes.merge(outcome, 1, Integer::sum);
    }

    private static SuppliedYacht toSupplied(NAUSYS_RestYacht yacht, SuppliedYacht.Operator operator, Dictionaries found, NausysYachtTerms.Terms terms) {
        Map<Long, VesselEquipment> equipment = new LinkedHashMap<>();
        Objects.requireNonNullElse(yacht.getStandardYachtEquipment(), List.<NAUSYS_RestYachtEquipment>of()).forEach(item -> {
            Equipment mapped = found.equipment().get(item.getEquipmentId());
            if (mapped != null) equipment.put(mapped.getId(), new VesselEquipment(mapped, item.getQuantity()));
        });
        return new SuppliedYacht(
                yacht.getId().toString(),
                operator,
                new SuppliedYacht.Specs(
                        yacht.getName() == null || yacht.getName().isBlank() ? "Yacht " + yacht.getId() : yacht.getName(),
                        found.models().get(yacht.getYachtModelId()),
                        found.sailTypes().get(yacht.getSailTypeId()),
                        found.steeringTypes().get(yacht.getSteeringTypeId()),
                        yacht.getDraft(),
                        yacht.getEnginePower(),
                        yacht.getGenoaTypeId(),
                        yacht.getFuelTank(),
                        yacht.getWaterTank(),
                        yacht.getWc(),
                        yacht.getCabins(),
                        yacht.getBerthsTotal(),
                        new ArrayList<>(equipment.values())
                ),
                yacht.getMaxPersons(),
                yacht.getMainPictureUrl(),
                Objects.requireNonNullElse(yacht.getPictures(), List.<NAUSYS_RestYachtPicture>of()).stream()
                        .map(picture -> YachtImage.builder()
                                .src(picture.getSrc())
                                .catalogPhoto(picture.getCatalogPhoto())
                                .layoutPicture(picture.getLayoutPicture())
                                .mainPicture(picture.getMainPicture())
                                .build())
                        .toList(),
                "CREWED".equals(yacht.getCharterType()) ? CharterType.SKIPPERED : CharterType.BAREBOAT,
                terms.schedules(),
                terms.rates(),
                true,
                null,
                null
        );
    }

    private static Set<Long> ids(JsonNode list) {
        Set<Long> ids = new HashSet<>();
        if (list.isArray()) list.forEach(id -> ids.add(id.asLong()));
        return ids;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asString();
    }

    static String international(JsonNode name) {
        if (name.isString()) return name.asString();
        String english = text(name, "textEN");
        if (english != null && !english.isBlank()) return english;
        for (JsonNode text : name) {
            if (text.isString() && !text.asString().isBlank()) return text.asString();
        }
        return "";
    }

    private static LocalTime time(String text) {
        if (text == null) return null;
        try {
            return LocalTime.parse(text.length() > 5 ? text.substring(0, 5) : text);
        }
        catch (DateTimeParseException e) {
            return null;
        }
    }
}
