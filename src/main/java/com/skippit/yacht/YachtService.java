package com.skippit.yacht;

import com.skippit.common.AbstractService;
import com.skippit.common.PageFilters;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import com.skippit.search.PriceBasis;
import com.skippit.search.PricedResults;
import com.skippit.search.YachtSearchFilters;
import com.skippit.storage.MediaUrls;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class YachtService extends AbstractService<Yacht, YachtRepository> {
    private final YachtOffers yachtOffers;
    private final GeographyService geographyService;
    private final MediaUrls mediaUrls;

    public YachtService(YachtRepository yachtRepository, YachtOffers yachtOffers, GeographyService geographyService, MediaUrls mediaUrls) {
        super(yachtRepository);
        this.yachtOffers = yachtOffers;
        this.geographyService = geographyService;
        this.mediaUrls = mediaUrls;
    }

    @Transactional(readOnly = true)
    public Optional<YachtDetailsResponse> findDetails(Long id, LocalDate from, LocalDate to, Integer guests, Locale locale) {
        Optional<Trip> trip = Trip.optional(from, to);
        requireGuests(guests);
        PlaceTree tree = geographyService.tree();
        return findPublished(id).flatMap(yacht -> {
            List<YachtSchedule> upcoming = yachtOffers.upcoming(yacht, tree);
            if (upcoming.isEmpty()) return Optional.empty();
            List<Long> points = upcoming.stream().map(period -> period.getDeparture().getId()).distinct().toList();
            List<YachtTripResponse> trips = trip
                    .map(dates -> yachtOffers.matches(id, points, dates, guests, false).stream().map(found -> YachtTripResponse.from(found, tree, locale)).toList())
                    .orElse(List.of());
            List<YachtDepartureResponse> departures = upcoming.stream().map(period -> YachtDepartureResponse.from(period, tree, locale)).toList();
            return Optional.of(YachtDetailsResponse.from(yacht, departures, trips, mediaUrls, locale));
        });
    }

    @Transactional(readOnly = true)
    public YachtCalendarResponse calendar(Long id, String departure, LocalDate arrival) {
        Place point = geographyService.requireOpenPoint(geographyService.tree(), departure);
        Yacht yacht = findPublished(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return yachtOffers.calendar(yacht, point, arrival);
    }

    @Transactional(readOnly = true)
    public List<YachtCategoryResponse> categories(Locale locale) {
        return repo.findPublishedCategories(Status.ACTIVE).stream()
                .map(category -> YachtCategoryResponse.from(category, locale))
                .sorted(Comparator.comparing(YachtCategoryResponse::name))
                .toList();
    }

    public List<Long> findPublicIds() {
        return repo.findPublishedIds(Status.ACTIVE);
    }

    private List<Long> searchPoints(PlaceTree tree, YachtSearchFilters filters) {
        return tree.openPointsWithin(geographyService.parseOptional(filters.getPlace()).orElse(null)).stream().map(Place::getId).toList();
    }

    @Transactional(readOnly = true)
    public List<Trip> nearby(YachtSearchFilters filters) {
        Trip trip = Trip.optional(filters.getFrom(), filters.getTo()).orElse(null);
        requirePriceRange(filters.getPriceFrom(), filters.getPriceTo());
        if (trip == null) return List.of();
        return yachtOffers.nearby(searchPoints(geographyService.tree(), filters), trip, filters);
    }

    @Transactional(readOnly = true)
    public Page<YachtSearchResultResponse> search(YachtSearchFilters filters, PageFilters pageFilters, String[] sort, Locale locale) {
        Trip trip = Trip.optional(filters.getFrom(), filters.getTo()).orElse(null);
        requirePriceRange(filters.getPriceFrom(), filters.getPriceTo());
        PlaceTree tree = geographyService.tree();
        List<Long> points = searchPoints(tree, filters);
        PageRequest pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        if (trip == null) {
            Map<Long, YachtOffers.Indicative> indicative = yachtOffers.indicative(points, filters.getGuests(), filters.getCategories()).stream()
                    .collect(Collectors.toMap(YachtOffers.Indicative::yachtId, Function.identity()));
            Page<PricedResults.Priced> page = PricedResults.page(indicative.values().stream().map(YachtOffers.Indicative::priced).toList(),
                    filters.getPriceFrom(), filters.getPriceTo(), sort, pageable);
            Map<Long, Yacht> yachts = yachtsOf(page);
            return page.map(priced -> {
                YachtOffers.Indicative found = indicative.get(priced.id());
                return YachtSearchResultResponse.from(yachts.get(priced.id()),
                        found.points().stream().map(point -> tree.response(point, locale)).toList(),
                        found.offer(), found.basis(), found.stayNights(), found.stay(), mediaUrls, locale);
            });
        }
        Page<PricedResults.Priced> page = PricedResults.page(
                yachtOffers.priced(points, trip, filters.getGuests(), filters.getCategories()),
                filters.getPriceFrom(), filters.getPriceTo(), sort, pageable);
        Map<Long, Yacht> yachts = yachtsOf(page);
        Map<Long, List<Place>> departures = yachtOffers.departures(yachts.keySet(), points, trip);
        return page.map(priced -> YachtSearchResultResponse.from(
                yachts.get(priced.id()),
                departures.getOrDefault(priced.id(), List.of()).stream().map(point -> tree.response(point, locale)).toList(),
                priced.offer(), PriceBasis.TRIP, null, null, mediaUrls, locale));
    }

    private Map<Long, Yacht> yachtsOf(Page<PricedResults.Priced> page) {
        List<Long> ids = page.getContent().stream().map(PricedResults.Priced::id).toList();
        return repo.findAllById(ids).stream().collect(Collectors.toMap(Yacht::getId, Function.identity()));
    }

    public Optional<Yacht> findPublished(Long id) {
        return findById(id).filter(yacht -> yacht.getStatus() == Status.ACTIVE && Boolean.TRUE.equals(yacht.getCurrent()) && yacht.getReview() == null);
    }

    public static void requireGuests(Integer guests) {
        if (guests != null && guests < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A trip needs at least one guest");
        }
    }

    public static void requirePriceRange(Integer priceFrom, Integer priceTo) {
        if (priceFrom != null && priceTo != null && priceFrom > priceTo) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The lowest price is above the highest");
        }
    }
}
