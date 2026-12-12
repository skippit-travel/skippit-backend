package com.skippit.location;

import com.skippit.common.Status;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class AdminGeographyService {
    private static final Set<Status> PLACE_STATUSES = Set.of(Status.ACTIVE, Status.DISABLED);

    private final GeographyService geographyService;
    private final PlaceRepository placeRepository;
    private final CountryRepository countryRepository;

    public AdminGeographyService(GeographyService geographyService, PlaceRepository placeRepository, CountryRepository countryRepository) {
        this.geographyService = geographyService;
        this.placeRepository = placeRepository;
        this.countryRepository = countryRepository;
    }

    private record Usage(Map<GeoRef, Set<Long>> crew, Map<Long, Set<Long>> yachts, Map<Long, Set<Long>> bookings) {
        Set<Long> of(Map<Long, Set<Long>> usage, Stream<Place> places) {
            return places.flatMap(place -> usage.getOrDefault(place.getId(), Set.of()).stream()).collect(Collectors.toSet());
        }
    }

    private Usage usage() {
        Map<GeoRef, Set<Long>> crew = new HashMap<>();
        placeRepository.findCrewDepartureScopes().forEach(row ->
                crew.computeIfAbsent(GeographyService.scopeOf(row), ref -> new HashSet<>()).add(((Number) row[2]).longValue()));
        return new Usage(crew, group(placeRepository.findYachtDepartures()), group(placeRepository.findUpcomingBookingDepartures()));
    }

    private static Map<Long, Set<Long>> group(List<Object[]> rows) {
        Map<Long, Set<Long>> grouped = new HashMap<>();
        rows.forEach(row -> grouped.computeIfAbsent(((Number) row[0]).longValue(), id -> new HashSet<>()).add(((Number) row[1]).longValue()));
        return grouped;
    }

    private GeoImpact impact(Usage usage, Collection<Place> places, Stream<GeoRef> extraCrewScopes) {
        Set<Long> crew = Stream.concat(places.stream().map(GeoRef::of), extraCrewScopes)
                .flatMap(ref -> usage.crew().getOrDefault(ref, Set.of()).stream())
                .collect(Collectors.toSet());
        return new GeoImpact(places.size(), crew.size(), usage.of(usage.yachts(), places.stream()).size(), usage.of(usage.bookings(), places.stream()).size());
    }

    @Transactional(readOnly = true)
    public List<AdminCountryResponse> findCountries() {
        PlaceTree tree = geographyService.tree();
        Usage usage = usage();
        return tree.countries().stream()
                .map(country -> countryResponse(tree, usage, country))
                .toList();
    }

    private AdminCountryResponse countryResponse(PlaceTree tree, Usage usage, Country country) {
        List<Place> places = tree.places().stream().filter(place -> place.getCountry().getId().equals(country.getId())).toList();
        return AdminCountryResponse.from(country, impact(usage, places, Stream.of(GeoRef.of(country))), placeRepository.countCompanies(country.getId()));
    }

    public AdminCountryResponse saveCountry(Long id, AdminCountryDto dto) {
        String iso = dto.iso().toUpperCase(Locale.ROOT);
        Country country = id == null ? new Country() : countryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (id == null ? countryRepository.existsByIso(iso) : countryRepository.existsByIsoAndIdNot(iso, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another country has ISO code " + iso);
        }
        country.setStatus(Objects.requireNonNullElse(dto.status(), Status.ACTIVE));
        country.setIso(iso);
        country.setCode(dto.code());
        country.setName(dto.nameTranslations());
        country.setMarketEnabled(Boolean.TRUE.equals(dto.marketEnabled()));
        countryRepository.save(country);
        return countryResponse(geographyService.tree(), usage(), country);
    }

    public void deleteCountry(Long id) {
        if (!countryRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (placeRepository.existsByCountryId(id) || placeRepository.countCompanies(id) > 0 || placeRepository.hasCountryCrewAreas(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The country is still used");
        }
        countryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<AdminPlaceResponse> findPlaces() {
        PlaceTree tree = geographyService.tree();
        Usage usage = usage();
        Map<Long, Long> nausysIds = nausysLocationIds();
        return tree.places().stream().map(place -> placeResponse(tree, usage, nausysIds, place)).toList();
    }

    private Map<Long, Long> nausysLocationIds() {
        return placeRepository.findNausysLocationIds().stream()
                .collect(Collectors.toMap(row -> ((Number) row[0]).longValue(), row -> ((Number) row[1]).longValue(), (first, second) -> first));
    }

    private AdminPlaceResponse placeResponse(PlaceTree tree, Usage usage, Map<Long, Long> nausysIds, Place place) {
        List<Place> subtree = Stream.concat(Stream.of(place), tree.descendants(place)).toList();
        GeoImpact impact = impact(usage, subtree, Stream.empty());
        List<String> ancestors = new ArrayList<>(tree.ancestors(place).stream().map(each -> each.getName().getTextEN()).toList());
        Country country = tree.countryOf(place);
        ancestors.add(country.getName().getTextEN());
        return new AdminPlaceResponse(
                place.getId(),
                GeoRef.of(place).toString(),
                place.getStatus(),
                place.getKind(),
                country.getId(),
                (place.getParent() == null ? GeoRef.of(country) : GeoRef.of(place.getParent())).toString(),
                place.getName().getTextEN(),
                ancestors,
                place.getName(),
                place.getAliases(),
                place.getLatitude(),
                place.getLongitude(),
                nausysIds.get(place.getId()),
                tree.isOpen(place),
                new GeoImpact(impact.places() - 1, impact.crew(), impact.yachts(), impact.upcomingBookings())
        );
    }

    public AdminPlaceResponse savePlace(Long id, AdminPlaceDto dto) {
        PlaceTree tree = geographyService.tree();
        Place place = id == null ? new Place() : tree.place(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        GeoRef parentRef = GeoRef.parse(dto.parent());
        Place parent = parentRef.country() ? null : tree.place(parentRef.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown parent " + parentRef));
        Country country = parent != null ? tree.countryOf(parent) : tree.country(parentRef.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown parent " + parentRef));
        if (parent != null && id != null && (parent.getId().equals(id) || tree.descendants(place).anyMatch(descendant -> descendant.getId().equals(parent.getId())))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A place cannot sit under itself");
        }
        PlaceKind parentKind = parent == null ? PlaceKind.COUNTRY : parent.getKind();
        if (dto.kind() == PlaceKind.COUNTRY || !dto.kind().allowedParents().contains(parentKind)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A " + dto.kind() + " cannot sit under a " + parentKind);
        }
        if (!PLACE_STATUSES.contains(dto.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A place is ACTIVE or DISABLED");
        }
        if ((dto.latitude() == null) != (dto.longitude() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give both coordinates or none");
        }
        boolean moves = id != null && (place.getKind() != dto.kind() || !Objects.equals(parentIdOf(place), parent == null ? null : parent.getId())
                || !place.getCountry().getId().equals(country.getId()));
        if (moves && hasDependents(tree, place)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Crew, yachts, bookings or places depend on this place, so it cannot move");
        }
        String name = dto.nameTranslations().getTextEN().trim();
        boolean taken = tree.places().stream()
                .filter(sibling -> !sibling.getId().equals(id))
                .filter(sibling -> sibling.getCountry().getId().equals(country.getId()) && Objects.equals(parentIdOf(sibling), parent == null ? null : parent.getId()))
                .anyMatch(sibling -> sibling.getName().getTextEN().trim().equalsIgnoreCase(name));
        if (taken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A place named " + name + " already sits there");
        }
        if (dto.nausysLocationId() != null && dto.kind() != PlaceKind.DEPARTURE_POINT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only a departure point links to a Nausys location");
        }
        if (dto.nausysLocationId() != null && placeRepository.findPlaceIdsByNausysLocationId(dto.nausysLocationId()).stream().anyMatch(other -> !other.equals(id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another place links to Nausys location " + dto.nausysLocationId());
        }

        place.setStatus(dto.status());
        place.setKind(dto.kind());
        place.setCountry(country);
        place.setParent(parent);
        place.setParentKind(parent == null ? null : parent.getKind());
        place.setName(dto.nameTranslations());
        place.setAliases(dto.aliases() == null ? new ArrayList<>() : dto.aliases().stream().map(String::trim).distinct().toList());
        place.setLatitude(dto.latitude());
        place.setLongitude(dto.longitude());
        Place saved = placeRepository.saveAndFlush(place);
        placeRepository.deleteNausysMapping(saved.getId());
        if (dto.nausysLocationId() != null) {
            placeRepository.insertNausysMapping(saved.getId(), dto.nausysLocationId());
        }
        PlaceTree updated = geographyService.tree();
        return placeResponse(updated, usage(), nausysLocationIds(), updated.place(saved.getId()).orElseThrow());
    }

    public void deletePlace(Long id) {
        PlaceTree tree = geographyService.tree();
        Place place = tree.place(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (hasDependents(tree, place)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Crew, yachts, bookings or places depend on this place");
        }
        placeRepository.deleteNausysMapping(id);
        placeRepository.delete(place);
    }

    private boolean hasDependents(PlaceTree tree, Place place) {
        return !tree.children(place).isEmpty()
                || placeRepository.hasCrewAreas(place.getId())
                || placeRepository.hasYachts(place.getId())
                || placeRepository.hasBookings(place.getId());
    }

    private static Long parentIdOf(Place place) {
        return place.getParent() == null ? null : place.getParent().getId();
    }
}
