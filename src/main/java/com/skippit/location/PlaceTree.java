package com.skippit.location;

import com.skippit.common.Status;
import com.skippit.common.Translation;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PlaceTree {
    private final Map<Long, Country> countries;
    private final Map<Long, Place> places;
    private final Map<Long, List<Place>> children;

    public PlaceTree(List<Country> countries, List<Place> places) {
        this.countries = countries.stream().collect(Collectors.toMap(Country::getId, Function.identity()));
        this.places = places.stream().collect(Collectors.toMap(Place::getId, Function.identity(), (first, second) -> first, LinkedHashMap::new));
        this.children = places.stream()
                .filter(place -> place.getParent() != null)
                .collect(Collectors.groupingBy(place -> place.getParent().getId()));
    }

    public Optional<Place> place(Long id) {
        return Optional.ofNullable(places.get(id));
    }

    public Optional<Country> country(Long id) {
        return Optional.ofNullable(countries.get(id));
    }

    public Collection<Place> places() {
        return places.values();
    }

    public Collection<Country> countries() {
        return countries.values();
    }

    public boolean exists(GeoRef ref) {
        return ref.country() ? countries.containsKey(ref.id()) : places.containsKey(ref.id());
    }

    public Country countryOf(Place place) {
        return countries.get(place.getCountry().getId());
    }

    public List<Place> ancestors(Place place) {
        List<Place> ancestors = new ArrayList<>();
        for (Place parent = parentOf(place); parent != null; parent = parentOf(parent)) {
            ancestors.add(parent);
        }
        return ancestors;
    }

    public List<Place> children(Place place) {
        return children.getOrDefault(place.getId(), List.of());
    }

    public Stream<Place> descendants(Place place) {
        return children(place).stream().flatMap(child -> Stream.concat(Stream.of(child), descendants(child)));
    }

    public boolean isOpen(Country country) {
        return country != null && country.isOpenMarket();
    }

    public boolean isOpen(Place place) {
        return place != null
                && isOpen(countryOf(place))
                && Stream.concat(Stream.of(place), ancestors(place).stream()).allMatch(each -> each.anyStatus(Status.ACTIVE));
    }

    public boolean isOpen(GeoRef ref) {
        return ref.country() ? isOpen(countries.get(ref.id())) : isOpen(places.get(ref.id()));
    }

    public boolean isOpenPoint(Place place) {
        return place != null && place.getKind() == PlaceKind.DEPARTURE_POINT && isOpen(place);
    }

    public Stream<Place> openPlaces() {
        return places.values().stream().filter(this::isOpen);
    }

    public Stream<Country> openCountries() {
        return countries.values().stream().filter(this::isOpen);
    }

    public List<Place> openPointsWithin(GeoRef ref) {
        Stream<Place> candidates;
        if (ref == null) {
            candidates = places.values().stream();
        }
        else if (!isOpen(ref)) {
            return List.of();
        }
        else if (ref.country()) {
            candidates = places.values().stream().filter(place -> place.getCountry().getId() == ref.id());
        }
        else {
            Place place = places.get(ref.id());
            candidates = Stream.concat(Stream.of(place), descendants(place));
        }
        return candidates.filter(this::isOpenPoint).toList();
    }

    public Set<GeoRef> scopesMatching(GeoRef ref) {
        if (ref == null) {
            return Stream.concat(openCountries().map(GeoRef::of), openPlaces().map(GeoRef::of)).collect(Collectors.toSet());
        }
        if (!isOpen(ref)) {
            return Set.of();
        }
        Set<GeoRef> scopes = new HashSet<>();
        if (ref.country()) {
            scopes.add(ref);
            openPlaces().filter(place -> place.getCountry().getId() == ref.id()).map(GeoRef::of).forEach(scopes::add);
            return scopes;
        }
        Place place = places.get(ref.id());
        scopes.add(GeoRef.of(countryOf(place)));
        scopes.add(ref);
        ancestors(place).stream().map(GeoRef::of).forEach(scopes::add);
        descendants(place).filter(this::isOpen).map(GeoRef::of).forEach(scopes::add);
        return scopes;
    }

    public boolean covers(Collection<GeoRef> coverage, Place point) {
        if (!isOpenPoint(point)) return false;
        Set<GeoRef> scopes = scopesMatching(GeoRef.of(point));
        return coverage.stream().anyMatch(scopes::contains);
    }

    public List<Place> coveredPoints(Collection<GeoRef> coverage, GeoRef within) {
        return openPointsWithin(within).stream().filter(point -> covers(coverage, point)).toList();
    }

    public PlaceResponse response(GeoRef ref, Locale locale) {
        return ref.country() ? PlaceResponse.from(countries.get(ref.id()), locale) : response(places.get(ref.id()), locale);
    }

    public PlaceResponse response(Long placeId, Locale locale) {
        return response(places.get(placeId), locale);
    }

    public PlaceResponse response(Place place, Locale locale) {
        if (place == null) return null;
        List<String> ancestorNames = new ArrayList<>(ancestors(place).stream().map(each -> each.getName().get(locale)).toList());
        ancestorNames.add(countryOf(place).getName().get(locale));
        return PlaceResponse.from(place, ancestorNames, locale);
    }

    public List<PlaceResponse> search(String query, Collection<GeoRef> candidates, Locale locale, int limit) {
        String needle = normalize(query == null ? "" : query.trim());
        record Match(GeoRef ref, int rank, int depth, String name) {}
        return candidates.stream()
                .map(ref -> new Match(ref, needle.isEmpty() ? 0 : rank(ref, needle), depth(ref), nameOf(ref, locale)))
                .filter(match -> match.rank() >= 0)
                .sorted(Comparator.comparingInt(Match::rank).thenComparingInt(Match::depth).thenComparing(Match::name))
                .limit(limit)
                .map(match -> response(match.ref(), locale))
                .toList();
    }

    private int rank(GeoRef ref, String needle) {
        List<String> own = ownTexts(ref);
        if (own.stream().anyMatch(needle::equals)) return 0;
        if (own.stream().anyMatch(text -> text.startsWith(needle))) return 1;
        Set<String> words = Stream.concat(own.stream(), contextTexts(ref).stream())
                .flatMap(text -> Stream.of(text.split("[^\\p{L}\\p{N}]+")))
                .collect(Collectors.toSet());
        if (Stream.of(needle.split("\\s+")).allMatch(token -> words.stream().anyMatch(word -> word.startsWith(token)))) return 2;
        if (own.stream().anyMatch(text -> text.contains(needle))) return 3;
        return -1;
    }

    private List<String> ownTexts(GeoRef ref) {
        if (ref.country()) {
            return namesOf(countries.get(ref.id()).getName()).map(PlaceTree::normalize).toList();
        }
        Place place = places.get(ref.id());
        return Stream.concat(namesOf(place.getName()), place.getAliases().stream()).map(PlaceTree::normalize).toList();
    }

    private List<String> contextTexts(GeoRef ref) {
        if (ref.country()) return List.of();
        Place place = places.get(ref.id());
        return Stream.concat(ancestors(place).stream().map(Place::getName), Stream.of(countryOf(place).getName()))
                .flatMap(PlaceTree::namesOf)
                .map(PlaceTree::normalize)
                .toList();
    }

    private int depth(GeoRef ref) {
        return ref.country() ? 0 : places.get(ref.id()).getKind().ordinal();
    }

    private String nameOf(GeoRef ref, Locale locale) {
        return ref.country() ? countries.get(ref.id()).getName().get(locale) : places.get(ref.id()).getName().get(locale);
    }

    private Place parentOf(Place place) {
        return place.getParent() == null ? null : places.get(place.getParent().getId());
    }

    private static Stream<String> namesOf(Translation name) {
        return Stream.of(name.getTextEN(), name.getTextEL()).filter(Objects::nonNull);
    }

    public static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('ς', 'σ');
    }
}
