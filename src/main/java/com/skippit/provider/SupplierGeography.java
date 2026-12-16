package com.skippit.provider;

import com.skippit.common.Status;
import com.skippit.common.Translation;
import com.skippit.location.Country;
import com.skippit.location.CountryRepository;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceKind;
import com.skippit.location.PlaceRepository;
import com.skippit.location.PlaceTree;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class SupplierGeography {
    public record SuppliedCountry(String key, String name, String alpha2, String alpha3) {}

    public record SuppliedRegion(String key, String name, String countryKey) {}

    public record SuppliedLocation(String key, String name, String regionKey, Double latitude, Double longitude) {}

    public enum Outcome { RESOLVED, CLOSED_MARKET, UNRESOLVED, EXCLUDED }

    public record Resolved(Outcome outcome, Place point, String detail) {
        static Resolved of(Place point) {
            return new Resolved(Outcome.RESOLVED, point, null);
        }

        static Resolved not(Outcome outcome, String detail) {
            return new Resolved(outcome, null, detail);
        }
    }

    private static final Map<String, String> ALPHA2_BY_ALPHA3 = Arrays.stream(Locale.getISOCountries())
            .collect(Collectors.toMap(code -> Locale.of("", code).getISO3Country(), code -> code, (first, second) -> first));

    private final ExternalRefRepository refs;
    private final PlaceRepository places;
    private final CountryRepository countries;
    private final PlaceReviewRepository reviews;
    private final GeographyService geography;

    public SupplierGeography(
            ExternalRefRepository refs,
            PlaceRepository places,
            CountryRepository countries,
            PlaceReviewRepository reviews,
            GeographyService geography
    ) {
        this.refs = refs;
        this.places = places;
        this.countries = countries;
        this.reviews = reviews;
        this.geography = geography;
    }

    public Map<String, Resolved> resolve(
            ProviderConnection connection,
            Map<String, SuppliedCountry> suppliedCountries,
            Map<String, SuppliedRegion> suppliedRegions,
            Collection<SuppliedLocation> locations,
            Map<String, List<String>> affected
    ) {
        Run run = new Run(connection, refIndex(connection), geography.tree(), affected);
        Map<String, Resolved> resolved = new LinkedHashMap<>();
        for (SuppliedLocation location : locations) {
            resolved.put(location.key(), run.location(location, suppliedRegions, suppliedCountries));
        }
        return resolved;
    }

    private Map<ExternalRefKind, Map<String, ExternalRef>> refIndex(ProviderConnection connection) {
        Map<ExternalRefKind, Map<String, ExternalRef>> index = new EnumMap<>(ExternalRefKind.class);
        for (ExternalRefKind kind : List.of(ExternalRefKind.COUNTRY, ExternalRefKind.REGION, ExternalRefKind.LOCATION)) {
            index.put(kind, refs.findAllByConnectionIdAndKind(connection.getId(), kind).stream()
                    .collect(Collectors.toMap(ExternalRef::getExternalKey, ref -> ref)));
        }
        return index;
    }

    private final class Run {
        private final ProviderConnection connection;
        private final Map<ExternalRefKind, Map<String, ExternalRef>> known;
        private final Map<String, List<String>> affected;
        private final Map<String, Optional<Country>> countryByKey = new HashMap<>();
        private final Map<String, Optional<Place>> regionByKey = new HashMap<>();
        private final Map<String, Resolved> failedCountry = new HashMap<>();
        private final Map<String, Resolved> failedRegion = new HashMap<>();
        private final Map<String, Set<String>> affectedRegions = new HashMap<>();
        private PlaceTree tree;

        Run(ProviderConnection connection, Map<ExternalRefKind, Map<String, ExternalRef>> known, PlaceTree tree, Map<String, List<String>> affected) {
            this.connection = connection;
            this.known = known;
            this.tree = tree;
            this.affected = affected;
        }

        Resolved location(SuppliedLocation location, Map<String, SuppliedRegion> suppliedRegions, Map<String, SuppliedCountry> suppliedCountries) {
            List<String> listings = affected.getOrDefault(location.key(), List.of());
            SuppliedRegion region = suppliedRegions.get(location.regionKey());
            SuppliedCountry country = region == null ? null : suppliedCountries.get(region.countryKey());
            if (region == null || country == null) {
                queue(ExternalRefKind.LOCATION, location.key(), location.name(), PlaceReviewReason.MISSING,
                        "The supplier gives no region or country for this location", List.of(), listings, null, null, null);
                return Resolved.not(Outcome.UNRESOLVED, "location " + location.key() + " has no known region or country");
            }
            affectedRegions.computeIfAbsent(region.key(), key -> new LinkedHashSet<>()).addAll(listings);
            Optional<Country> resolvedCountry = countryByKey.computeIfAbsent(country.key(), key -> country(country, listings));
            if (resolvedCountry.isEmpty()) return failedCountry.get(country.key());
            if (!resolvedCountry.get().isOpenMarket()) {
                return Resolved.not(Outcome.CLOSED_MARKET, "the market of " + resolvedCountry.get().getIso() + " is closed");
            }
            Optional<Place> resolvedRegion = regionByKey.computeIfAbsent(region.key(), key -> region(region, resolvedCountry.get()));
            if (resolvedRegion.isEmpty()) return failedRegion.get(region.key());
            return point(location, resolvedCountry.get(), resolvedRegion.get(), listings);
        }

        private Optional<Country> country(SuppliedCountry supplied, List<String> listings) {
            String code = isoCode(supplied);
            String fingerprint = String.valueOf(code);
            ExternalRef ref = known.get(ExternalRefKind.COUNTRY).get(supplied.key());
            if (ref != null) {
                if (ref.isExcluded()) return failCountry(supplied, Outcome.EXCLUDED, "excluded by an admin");
                if (fingerprint.equals(ref.getFingerprint()) || ref.isReviewed() && ref.getFingerprint() == null) {
                    closeReview(ExternalRefKind.COUNTRY, supplied.key());
                    return Optional.of(ref.getCountry());
                }
                queue(ExternalRefKind.COUNTRY, supplied.key(), supplied.name(), PlaceReviewReason.CHANGED,
                        "The supplier changed the country code to " + code, List.of(), listings, fingerprint, null, null);
                return failCountry(supplied, Outcome.UNRESOLVED, "country " + supplied.key() + " changed");
            }
            if (code == null) {
                queue(ExternalRefKind.COUNTRY, supplied.key(), supplied.name(), PlaceReviewReason.MISSING,
                        "The supplier gives no valid ISO code for this country", List.of(), listings, fingerprint, null, null);
                return failCountry(supplied, Outcome.UNRESOLVED, "country " + supplied.key() + " has no ISO code");
            }
            Country country = countries.findByIso(code).orElseGet(() -> countries.save(Country.builder()
                    .status(Status.ACTIVE)
                    .iso(code)
                    .name(Translation.builder().textEN(Optional.ofNullable(supplied.name()).filter(name -> !name.isBlank())
                            .orElse(Locale.of("", code).getDisplayCountry(Locale.ENGLISH))).build())
                    .marketEnabled(false)
                    .build()));
            link(ExternalRefKind.COUNTRY, supplied.key(), created -> created.setCountry(country), "ISO code " + code, fingerprint);
            closeReview(ExternalRefKind.COUNTRY, supplied.key());
            return Optional.of(country);
        }

        private Optional<Country> failCountry(SuppliedCountry supplied, Outcome outcome, String detail) {
            failedCountry.put(supplied.key(), Resolved.not(outcome, detail));
            return Optional.empty();
        }

        private Optional<Place> region(SuppliedRegion supplied, Country country) {
            List<String> listings = List.copyOf(affectedRegions.getOrDefault(supplied.key(), Set.of()));
            String fingerprint = supplied.countryKey() + "|" + normalize(supplied.name());
            ExternalRef ref = known.get(ExternalRefKind.REGION).get(supplied.key());
            if (ref != null) {
                if (ref.isExcluded()) return failRegion(supplied, Outcome.EXCLUDED, "region " + supplied.name() + " excluded by an admin");
                Optional<Place> linked = tree.place(ref.getPlace().getId())
                        .filter(place -> place.getKind() == PlaceKind.REGION && place.getCountry().getId().equals(country.getId()));
                if (linked.isPresent() && fingerprint.equals(ref.getFingerprint())) {
                    closeReview(ExternalRefKind.REGION, supplied.key());
                    return linked;
                }
                queue(ExternalRefKind.REGION, supplied.key(), supplied.name(), PlaceReviewReason.CHANGED,
                        "The supplier changed this region since it was linked", candidates(ref.getPlace()), listings, fingerprint, country, null);
                return failRegion(supplied, Outcome.UNRESOLVED, "region " + supplied.name() + " changed");
            }
            String name = normalize(supplied.name());
            List<Place> matches = tree.places().stream()
                    .filter(place -> place.getKind() == PlaceKind.REGION && place.getCountry().getId().equals(country.getId()))
                    .filter(named(name))
                    .toList();
            if (matches.size() > 1) {
                queue(ExternalRefKind.REGION, supplied.key(), supplied.name(), PlaceReviewReason.AMBIGUOUS,
                        "Several regions carry this name", ids(matches), listings, fingerprint, country, null);
                return failRegion(supplied, Outcome.UNRESOLVED, "region " + supplied.name() + " is ambiguous");
            }
            Place region = matches.isEmpty() ? create(PlaceKind.REGION, country, null, supplied.name(), null, null) : matches.getFirst();
            link(ExternalRefKind.REGION, supplied.key(), created -> created.setPlace(region),
                    matches.isEmpty() ? "Created from the supplier's region" : "Same name in " + country.getIso(), fingerprint);
            closeReview(ExternalRefKind.REGION, supplied.key());
            return Optional.of(region);
        }

        private Optional<Place> failRegion(SuppliedRegion supplied, Outcome outcome, String detail) {
            failedRegion.put(supplied.key(), Resolved.not(outcome, detail));
            return Optional.empty();
        }

        private Place departureParent(SuppliedLocation supplied, Country country, Place region) {
            if (connection.getProvider() != ProviderType.NAUSYS || !"GR".equals(country.getIso())
                    || !normalize(region.getName().getTextEN()).equals("athens area/saronic/peloponese")) return region;

            String[] parts = normalize(supplied.name()).split(",", 2);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) return region;
            List<Place> destinations = tree.places().stream()
                    .filter(place -> place.getKind() == PlaceKind.DESTINATION && place.getCountry().getId().equals(country.getId()))
                    .filter(named(parts[0].trim()))
                    .toList();
            if (destinations.size() != 1) return region;
            Place destination = destinations.getFirst();
            return Set.of("attica", "saronic gulf", "peloponnese").contains(normalize(destination.getParent().getName().getTextEN()))
                    ? destination : region;
        }

        private Resolved point(SuppliedLocation supplied, Country country, Place region, List<String> listings) {
            String fingerprint = supplied.regionKey() + "|" + normalize(supplied.name());
            ExternalRef ref = known.get(ExternalRefKind.LOCATION).get(supplied.key());
            Place parent = departureParent(supplied, country, region);
            Place localRegion = parent.getKind() == PlaceKind.DESTINATION ? parent.getParent() : region;
            if (ref != null) {
                if (ref.isExcluded()) return Resolved.not(Outcome.EXCLUDED, "location " + supplied.name() + " excluded by an admin");
                Optional<Place> linked = tree.place(ref.getPlace().getId())
                        .filter(place -> place.getKind() == PlaceKind.DEPARTURE_POINT)
                        .filter(place -> tree.ancestors(place).stream().anyMatch(ancestor -> ancestor.getId().equals(region.getId())
                                || ancestor.getId().equals(ref.isReviewed() ? localRegion.getId() : parent.getId())));
                if (linked.isPresent() && (ref.isReviewed() && ref.getFingerprint() == null || fingerprint.equals(ref.getFingerprint()))) {
                    closeReview(ExternalRefKind.LOCATION, supplied.key());
                    return Resolved.of(linked.get());
                }
                queue(ExternalRefKind.LOCATION, supplied.key(), supplied.name(), PlaceReviewReason.CHANGED,
                        linked.isPresent() ? "The supplier renamed or moved this location since it was linked" : "The linked point is no longer in this region",
                        candidates(ref.getPlace()), listings, fingerprint, country, localRegion);
                return Resolved.not(Outcome.UNRESOLVED, "location " + supplied.name() + " changed");
            }
            String name = normalize(supplied.name());
            List<Place> namesakes = tree.places().stream()
                    .filter(place -> place.getCountry().getId().equals(country.getId()))
                    .filter(place -> place.getKind() == PlaceKind.DEPARTURE_POINT || place.getKind() == PlaceKind.DESTINATION)
                    .filter(named(name))
                    .toList();
            List<Place> points = namesakes.stream()
                    .filter(place -> place.getKind() == PlaceKind.DEPARTURE_POINT)
                    .filter(place -> tree.ancestors(place).stream().anyMatch(ancestor -> ancestor.getId().equals(parent.getId())))
                    .toList();
            if (points.size() == 1 && namesakes.size() == 1) {
                link(ExternalRefKind.LOCATION, supplied.key(), created -> created.setPlace(points.getFirst()), "Same name in " + parent.getName().getTextEN(), fingerprint);
                closeReview(ExternalRefKind.LOCATION, supplied.key());
                return Resolved.of(points.getFirst());
            }
            if (!namesakes.isEmpty()) {
                List<Long> candidates = Stream.concat(namesakes.stream(), namesakes.stream()
                                .filter(place -> place.getKind() == PlaceKind.DESTINATION)
                                .flatMap(tree::descendants)
                                .filter(place -> place.getKind() == PlaceKind.DEPARTURE_POINT))
                        .map(Place::getId)
                        .distinct()
                        .toList();
                String detail = points.isEmpty() && namesakes.stream().allMatch(place -> place.getKind() == PlaceKind.DESTINATION)
                        ? "The supplier's location carries the name of a destination, not of one departure point"
                        : "Several places carry this name";
                queue(ExternalRefKind.LOCATION, supplied.key(), supplied.name(), PlaceReviewReason.AMBIGUOUS, detail, candidates, listings, fingerprint, country, localRegion);
                return Resolved.not(Outcome.UNRESOLVED, "location " + supplied.name() + " is ambiguous");
            }
            Place point = create(PlaceKind.DEPARTURE_POINT, country, parent, supplied.name(), supplied.latitude(), supplied.longitude());
            link(ExternalRefKind.LOCATION, supplied.key(), created -> created.setPlace(point), "Created in " + parent.getName().getTextEN(), fingerprint);
            closeReview(ExternalRefKind.LOCATION, supplied.key());
            return Resolved.of(point);
        }

        private Place create(PlaceKind kind, Country country, Place parent, String name, Double latitude, Double longitude) {
            Place place = places.saveAndFlush(Place.builder()
                    .status(Status.ACTIVE)
                    .kind(kind)
                    .country(country)
                    .parent(parent)
                    .parentKind(parent == null ? null : parent.getKind())
                    .name(Translation.builder().textEN(name.trim()).build())
                    .latitude(latitude == null || longitude == null ? null : latitude)
                    .longitude(latitude == null || longitude == null ? null : longitude)
                    .build());
            tree = geography.tree();
            return place;
        }

        private void link(ExternalRefKind kind, String key, Consumer<ExternalRef> target, String evidence, String fingerprint) {
            ExternalRef ref = ExternalRef.builder()
                    .status(Status.ACTIVE)
                    .connection(connection)
                    .kind(kind)
                    .scope("")
                    .externalKey(key)
                    .evidence(evidence)
                    .fingerprint(fingerprint)
                    .build();
            target.accept(ref);
            known.get(kind).put(key, refs.save(ref));
        }

        private void queue(ExternalRefKind kind, String key, String name, PlaceReviewReason reason, String detail, List<Long> candidates, List<String> listings,
                           String fingerprint, Country country, Place region) {
            PlaceReview review = reviews.findByConnectionIdAndKindAndExternalKey(connection.getId(), kind, key)
                    .orElseGet(() -> PlaceReview.builder().connection(connection).kind(kind).externalKey(key).build());
            if (review.getStatus() != Status.ACTIVE || review.getReason() != reason) {
                review.setStatus(Status.ACTIVE);
                review.setReason(reason);
                review.setResolution(null);
                review.setResolvedBy(null);
                review.setResolvedAt(null);
            }
            review.setSupplierName(name);
            review.setFingerprint(fingerprint);
            review.setCountry(country);
            review.setRegion(region);
            review.setDetail(detail);
            review.setCandidates(new ArrayList<>(candidates));
            review.setAffected(new ArrayList<>(listings));
            reviews.save(review);
        }

        private void closeReview(ExternalRefKind kind, String key) {
            reviews.findByConnectionIdAndKindAndExternalKey(connection.getId(), kind, key)
                    .filter(review -> review.getStatus() == Status.ACTIVE)
                    .ifPresent(review -> {
                        review.setStatus(Status.DISABLED);
                        review.setResolution("Matched automatically");
                        review.setResolvedAt(LocalDateTime.now());
                    });
        }

        private Predicate<Place> named(String name) {
            return place -> namesOf(place).contains(name);
        }
    }

    public static Set<String> namesOf(Place place) {
        return Stream.concat(Stream.of(place.getName().getTextEN(), place.getName().getTextEL()), place.getAliases().stream())
                .filter(Objects::nonNull)
                .map(SupplierGeography::normalize)
                .collect(Collectors.toSet());
    }

    public static String normalize(String name) {
        return name == null ? "" : PlaceTree.normalize(name.trim().replaceAll("\\s+", " "));
    }

    private static String isoCode(SuppliedCountry supplied) {
        Set<String> known = Set.of(Locale.getISOCountries());
        String alpha2 = supplied.alpha2() == null ? null : supplied.alpha2().trim().toUpperCase(Locale.ROOT);
        if (alpha2 != null && known.contains(alpha2)) return alpha2;
        String alpha3 = supplied.alpha3() == null ? null : supplied.alpha3().trim().toUpperCase(Locale.ROOT);
        return alpha3 == null ? null : ALPHA2_BY_ALPHA3.get(alpha3);
    }

    private static List<Long> candidates(Place place) {
        return place == null ? List.of() : List.of(place.getId());
    }

    private static List<Long> ids(List<Place> places) {
        return places.stream().map(Place::getId).toList();
    }
}
