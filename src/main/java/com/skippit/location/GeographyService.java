package com.skippit.location;

import com.skippit.common.Status;
import com.skippit.product.ProductType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class GeographyService {
    private static final int SEARCH_LIMIT = 200;

    private final PlaceRepository placeRepository;
    private final CountryRepository countryRepository;

    public GeographyService(PlaceRepository placeRepository, CountryRepository countryRepository) {
        this.placeRepository = placeRepository;
        this.countryRepository = countryRepository;
    }

    public PlaceTree tree() {
        return new PlaceTree(countryRepository.findAll(), placeRepository.findAllWithParents());
    }

    public Optional<Country> findCountry(Long id) {
        return countryRepository.findById(id);
    }

    public List<CountryResponse> findAddressCountries(Locale locale) {
        return countryRepository.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(country -> CountryResponse.from(country, locale))
                .toList();
    }

    public List<PlaceResponse> search(String query, ProductType product, boolean setup, Locale locale) {
        PlaceTree tree = tree();
        Stream<GeoRef> open = Stream.concat(tree.openCountries().map(GeoRef::of), tree.openPlaces().map(GeoRef::of));
        if (!setup && product == ProductType.YACHT) {
            Set<Long> yachtPoints = Set.copyOf(placeRepository.findActiveYachtDepartureIds());
            open = open.filter(ref -> tree.openPointsWithin(ref).stream().anyMatch(point -> yachtPoints.contains(point.getId())));
        }
        else if (!setup && product != null) {
            Set<GeoRef> crewScopes = placeRepository.findActiveCrewDepartureScopes().stream().map(GeographyService::scopeOf).collect(Collectors.toSet());
            open = open.filter(ref -> tree.scopesMatching(ref).stream().anyMatch(crewScopes::contains));
        }
        return tree.search(query, open.toList(), locale, SEARCH_LIMIT);
    }

    public Optional<PlaceResponse> findOpen(String ref, Locale locale) {
        PlaceTree tree = tree();
        GeoRef parsed = GeoRef.parse(ref);
        return tree.exists(parsed) && tree.isOpen(parsed) ? Optional.of(tree.response(parsed, locale)) : Optional.empty();
    }

    public Optional<GeoRef> parseOptional(String ref) {
        return ref == null || ref.isBlank() ? Optional.empty() : Optional.of(GeoRef.parse(ref));
    }

    public List<GeoRef> validateSelection(PlaceTree tree, Collection<String> refs, Set<GeoRef> stored) {
        List<GeoRef> wanted = refs.stream().map(GeoRef::parse).distinct().toList();
        wanted.forEach(ref -> {
            if (!tree.exists(ref) || (!stored.contains(ref) && !tree.isOpen(ref))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown or disabled place " + ref);
            }
        });
        return wanted;
    }

    public Place requireOpenPoint(PlaceTree tree, String ref) {
        if (ref == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A departure point is required");
        }
        GeoRef parsed = GeoRef.parse(ref);
        return Optional.of(parsed)
                .filter(geoRef -> !geoRef.country())
                .flatMap(geoRef -> tree.place(geoRef.id()))
                .filter(tree::isOpenPoint)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not an open departure point: " + ref));
    }

    public Place requireCoveredPoint(PlaceTree tree, Collection<GeoRef> coverage, String ref) {
        Place point = requireOpenPoint(tree, ref);
        if (!tree.covers(coverage, point)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The skipper does not depart from " + ref);
        }
        return point;
    }

    public static GeoRef scopeOf(Object[] row) {
        Long countryId = row[0] == null ? null : ((Number) row[0]).longValue();
        Long placeId = row[1] == null ? null : ((Number) row[1]).longValue();
        return new GeoRef(countryId != null, Objects.requireNonNullElse(countryId, placeId));
    }
}
