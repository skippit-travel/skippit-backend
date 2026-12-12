package com.skippit.yacht;

import com.querydsl.core.BooleanBuilder;
import com.skippit.booking.OfferResponse;
import com.skippit.common.AbstractService;
import com.skippit.common.PageFilters;
import com.skippit.common.Status;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import com.skippit.search.SearchFilters;
import com.skippit.search.SearchProductPredicates;
import com.skippit.storage.MediaUrls;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class YachtService extends AbstractService<Yacht, YachtRepository> {
    @PersistenceContext
    private EntityManager entityManager;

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
    public Optional<YachtDetailsResponse> findDetails(Long id, LocalDate from, LocalDate to, Locale locale) {
        PlaceTree tree = geographyService.tree();
        Optional<YachtOffers.YachtOffer> offer = yachtOffers.find(id, from, to, null, tree);
        if (offer.isPresent()) {
            YachtOffers.YachtOffer found = offer.get();
            return Optional.of(details(found.yacht(), found.schedule(), OfferResponse.from(found.offer()), tree, locale));
        }
        return findById(id)
                .filter(yacht -> yacht.getStatus() == Status.ACTIVE && Boolean.TRUE.equals(yacht.getCurrent()) && yacht.getReview() == null)
                .flatMap(yacht -> yachtOffers.nextDeparture(yacht, tree).map(schedule -> details(yacht, schedule, null, tree, locale)));
    }

    private YachtDetailsResponse details(Yacht yacht, YachtSchedule schedule, OfferResponse offer, PlaceTree tree, Locale locale) {
        return YachtDetailsResponse.from(yacht, schedule, tree.response(schedule.getDeparture(), locale), offer, mediaUrls);
    }

    public List<Long> findPublicIds() {
        return repo.findPublishedIds(Status.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Page<YachtSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        LocalDate from = searchFilters.getFrom();
        LocalDate to = searchFilters.getTo();
        if (from != null && to != null && from.isAfter(to)) {
            return Page.empty(pageable);
        }
        YachtOffers.Trip trip = from != null && to != null ? YachtOffers.Trip.of(from, to) : null;

        List<Long> points = geographyService.tree()
                .openPointsWithin(geographyService.parseOptional(searchFilters.getPlace()).orElse(null))
                .stream()
                .map(Place::getId)
                .toList();
        if (points.isEmpty()) {
            return Page.empty(pageable);
        }

        QYacht yacht = QYacht.yacht;
        BooleanBuilder predicates = new BooleanBuilder(yachtOffers.searchable(yacht, points, trip, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
        List<LocalDate> days = trip == null ? List.of() : trip.days();
        Page<Yacht> page = SearchProductPredicates.fetchPage(
                entityManager, yacht, predicates, SearchProductPredicates.orderBy(yacht._super, sortArray, days), pageable);
        return page.map(listing -> YachtSearchResultResponse.from(listing, trip == null ? null : yachtOffers.offer(listing, trip), mediaUrls));
    }

    public List<LocalDate> freeDays(Long yachtId) {
        return yachtOffers.freeDays(yachtId);
    }
}
