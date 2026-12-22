package com.skippit.skipper;

import com.skippit.booking.Offer;
import com.skippit.booking.BookingRepository;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.ListUtils;
import com.skippit.common.PageFilters;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.email.EmailFacade;
import com.skippit.email.Recipient;
import com.skippit.listing.SkipperListingDto;
import com.skippit.listing.SkipperListingSummaryResponse;
import com.skippit.location.GeoRef;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import com.skippit.search.SearchFilters;
import com.skippit.search.PriceBasis;
import com.skippit.search.PricedResults;
import com.skippit.search.SearchProductPredicates;
import com.skippit.security.model.AuthUser;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import com.skippit.yacht.CharterType;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtOffers;
import com.skippit.yacht.YachtService;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Expression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SkipperService extends AbstractService<Skipper, SkipperRepository> {
    private final Logger logger = LoggerFactory.getLogger(SkipperService.class);

    private final MediaUrls mediaUrls;

    @PersistenceContext
    private EntityManager entityManager;

    private final BookingRepository bookingRepository;
    private final SkippitSettingsService skippitSettingsService;
    private final GeographyService geographyService;
    private final YachtOffers yachtOffers;
    private final EmailFacade emailFacade;

    public SkipperService(
            SkipperRepository repo,
            BookingRepository bookingRepository,
            MediaUrls mediaUrls,
            SkippitSettingsService skippitSettingsService,
            GeographyService geographyService,
            YachtOffers yachtOffers,
            EmailFacade emailFacade) {
        super(repo);
        this.mediaUrls = mediaUrls;
        this.bookingRepository = bookingRepository;
        this.skippitSettingsService = skippitSettingsService;
        this.geographyService = geographyService;
        this.yachtOffers = yachtOffers;
        this.emailFacade = emailFacade;
    }

    public Map<Long, Integer> getCompletedBookingCountsForSkippers(List<Long> skipperIds) {
        return bookingRepository
            .getCompletedBookingCountsForProducts(skipperIds, LocalDate.now(ZoneOffset.UTC))
            .stream().collect(Collectors.toMap(
                    row -> ((Number) row[0]).longValue(),
                    row -> ((Number) row[1]).intValue()
            ));
    }

    public Page<Skipper> findAllByUser(Long userId, Pageable pageable) {
        return repo.findAllByUserIdAndStatusNot(userId, Status.DELETED, pageable);
    }

    public long findAllByUserCount(Long userId) {
        return repo.countByUserIdAndStatusNot(userId, Status.DELETED);
    }

    public Optional<Skipper> findByUserAndSkipper(Long userId, Long skipperId) {
        return repo.findByIdAndUserIdAndStatusNot(skipperId, userId, Status.DELETED);
    }

    public void lock(Long skipperId) {
        repo.lockById(skipperId);
    }

    public boolean isOwner(AuthUser user, Long skipperId) {
        if ( user == null ) {
            return false;
        }
        return repo.findByIdAndUserIdAndStatusNot(skipperId, user.getId(), Status.DELETED)
                .isPresent();
    }

    @Transactional(readOnly = true)
    public Optional<SkipperProfileResponse> findProfileVisibleTo(AuthUser user, Long skipperId, Locale locale) {
        PlaceTree tree = geographyService.tree();
        return findById(skipperId)
                .filter(skipper -> skipper.anyStatus(Status.ACTIVE)
                        || (skipper.anyStatus(Status.PENDING, Status.DRAFT, Status.HIDDEN, Status.REJECTED) && isOwner(user, skipperId)))
                .map(skipper -> SkipperProfileResponse.from(
                        skipper, getCompletedBookingCountsForSkippers(List.of(skipper.getId())).get(skipper.getId()), mediaUrls, tree, locale));
    }

    @Transactional(readOnly = true)
    public List<SkipperListingSummaryResponse> findAllSummaries() {
        return repo.findAll()
                .stream()
                .map(SkipperListingSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SkipperListingDto> findAdminListing(Long skipperId) {
        return findById(skipperId).map(skipper -> TransformSkipper.toAdminListingDto(skipper, mediaUrls, geographyService.tree(), Locale.ENGLISH));
    }

    @Transactional(readOnly = true)
    public List<PlaceResponse> findDepartures(Long skipperId, String within, Locale locale) {
        Skipper skipper = findById(skipperId)
                .filter(found -> found.anyStatus(Status.ACTIVE))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        PlaceTree tree = geographyService.tree();
        return tree.coveredPoints(skipper.departureScopes(), geographyService.parseOptional(within).orElse(null))
                .stream()
                .map(point -> tree.response(point, locale))
                .sorted(Comparator.comparing(PlaceResponse::name))
                .toList();
    }

    public void replaceAreas(Skipper skipper, AreaPurpose purpose, List<String> refs) {
        PlaceTree tree = geographyService.tree();
        Set<GeoRef> stored = skipper.areas(purpose).stream().map(CrewArea::ref).collect(Collectors.toSet());
        skipper.replaceAreas(purpose, geographyService.validateSelection(tree, refs, stored)
                .stream()
                .map(ref -> CrewArea.of(skipper, purpose, ref, tree))
                .toList());
    }

    public Optional<SkipperListingSummaryResponse> changeStatus(Long skipperId, Status status) {
        lock(skipperId);
        return findById(skipperId).map(skipper -> {
            if (status == Status.ACTIVE && !skipper.anyStatus(Status.PENDING)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
            skipper.setStatus(status);
            if (status != Status.REJECTED) skipper.setRejectionReason(null);
            if (status == Status.ACTIVE) emailOwner(skipper, to -> emailFacade.sendListingApproved(to, skipperId));
            return SkipperListingSummaryResponse.from(skipper);
        });
    }

    public SkipperListingSummaryResponse reject(Long skipperId, String reason) {
        lock(skipperId);
        Skipper skipper = findById(skipperId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!skipper.anyStatus(Status.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        skipper.setStatus(Status.REJECTED);
        skipper.setRejectionReason(reason.trim());
        emailOwner(skipper, to -> emailFacade.sendListingRejected(to, skipperId, skipper.getRejectionReason()));
        return SkipperListingSummaryResponse.from(skipper);
    }

    private void emailOwner(Skipper skipper, Consumer<Recipient> send) {
        User owner = skipper.getUser();
        Optional<Recipient> recipient = owner.findRecipient();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    recipient.ifPresent(send);
                }
                catch (Exception e) {
                    logger.error("Could not send listing review email to user {}", owner.getId(), e);
                }
            }
        });
    }

    public int deleteAllForUser(Long userId) {
        return repo.markDeletedByUserId(userId);
    }

    public int deleteSkipper(Long skipperId, Long userId) {
        return repo.markDeletedByIdAndUserId(skipperId, userId);
    }

    public List<Long> findPublicIds() {
        return repo.findIdsByStatus(Status.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Page<SkipperSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        Trip trip = Trip.optional(searchFilters.getFrom(), searchFilters.getTo()).orElse(null);
        YachtService.requirePriceRange(searchFilters.getPriceFrom(), searchFilters.getPriceTo());
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        QSkipper skipper = QSkipper.skipper;
        BooleanBuilder predicate = new BooleanBuilder(skipper.status.eq(Status.ACTIVE));
        if (!ListUtils.isEmpty(searchFilters.getTypes())) {
            predicate.and(skipper.types.any().in(searchFilters.getTypes()));
        }
        if (!ListUtils.isEmpty(searchFilters.getLicenceTypes())) {
            predicate.and(skipper.licenceTypes.any().in(searchFilters.getLicenceTypes()));
        }
        if (!ListUtils.isEmpty(searchFilters.getLanguages())) {
            predicate.and(skipper.languages.any().code.in(searchFilters.getLanguages()));
        }
        Set<GeoRef> scopes = geographyService.tree().scopesMatching(geographyService.parseOptional(searchFilters.getPlace()).orElse(null));
        if (scopes.isEmpty()) {
            return Page.empty(pageable);
        }
        predicate.and(departsFromAny(skipper, scopes));
        return priced(predicate, trip, searchFilters.getPriceFrom(), searchFilters.getPriceTo(), sortArray, pageable);
    }

    @Transactional(readOnly = true)
    public Page<SkipperSearchResultResponse> findForYachtTrip(AuthUser user, Long yachtId, String departure, LocalDate from, LocalDate to, Integer guests,
                                                              PageFilters pageFilters, String[] sortArray) {
        Trip trip = Trip.optional(from, to).orElseThrow();
        YachtService.requireGuests(guests);
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        PlaceTree tree = geographyService.tree();
        Place point = geographyService.requireOpenPoint(tree, departure);
        Yacht yacht = yachtOffers.find(yachtId, point, trip, guests, false)
                .map(YachtOffers.YachtOffer::yacht)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable"));
        if (yacht.getCharterType() == CharterType.SKIPPERED) {
            return Page.empty(pageable);
        }
        return priced(tripCrew(user, point, tree), trip, null, null, sortArray, pageable);
    }

    @Transactional(readOnly = true)
    public boolean isEligibleForYachtTrip(AuthUser user, Long skipperId, Place point, Trip trip) {
        QSkipper skipper = QSkipper.skipper;
        BooleanBuilder predicate = tripCrew(user, point, geographyService.tree())
                .and(skipper.id.eq(skipperId))
                .and(SearchProductPredicates.availableFor(skipper._super, trip));
        return new JPAQuery<>(entityManager).select(skipper.id).from(skipper).where(predicate).fetchFirst() != null;
    }

    private static BooleanBuilder tripCrew(AuthUser user, Place point, PlaceTree tree) {
        QSkipper skipper = QSkipper.skipper;
        BooleanBuilder predicate = new BooleanBuilder(skipper.status.eq(Status.ACTIVE))
                .and(skipper.types.contains(CrewType.SKIPPER))
                .and(departsFromAny(skipper, tree.scopesMatching(GeoRef.of(point))));
        if (user != null) {
            predicate.and(skipper.user.id.ne(user.getId()));
        }
        return predicate;
    }

    private Page<SkipperSearchResultResponse> priced(BooleanBuilder predicate, Trip trip, Integer priceFrom, Integer priceTo, String[] sortArray, Pageable pageable) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        if (trip != null && trip.startsBefore(today)) {
            return Page.empty(pageable);
        }
        QSkipper skipper = QSkipper.skipper;
        if (trip != null) {
            predicate.and(SearchProductPredicates.availableFor(skipper._super, trip));
        }
        Expression<Long> amount = trip == null ? SearchProductPredicates.lowestFreePrice(skipper._super, today) : SearchProductPredicates.tripAmount(skipper._super, trip);
        SkippitSettings settings = skippitSettingsService.settings();
        List<PricedResults.Priced> candidates = new JPAQuery<>(entityManager)
                .select(skipper.id, skipper.insertedAt, amount)
                .from(skipper)
                .where(predicate)
                .fetch()
                .stream()
                .map(row -> {
                    Long base = row.get(amount);
                    return new PricedResults.Priced(row.get(skipper.id), row.get(skipper.insertedAt), base == null ? null : Offer.of(Math.toIntExact(base), settings));
                })
                .toList();
        Page<PricedResults.Priced> page = PricedResults.page(candidates, priceFrom, priceTo, sortArray, pageable);
        List<Long> ids = page.getContent().stream().map(PricedResults.Priced::id).toList();
        Map<Long, Skipper> skippers = repo.findAllById(ids).stream().collect(Collectors.toMap(Skipper::getId, Function.identity()));
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForSkippers(ids);
        PriceBasis basis = trip == null ? PriceBasis.FROM_PER_DAY : PriceBasis.TRIP;
        return page.map(priced -> SkipperSearchResultResponse.from(skippers.get(priced.id()), priced.offer(), basis, completedBookings.get(priced.id()), mediaUrls));
    }

    private static BooleanBuilder departsFromAny(QSkipper skipper, Set<GeoRef> scopes) {
        QCrewArea area = QCrewArea.crewArea;
        List<Long> countryIds = scopes.stream().filter(GeoRef::country).map(GeoRef::id).toList();
        List<Long> placeIds = scopes.stream().filter(scope -> !scope.country()).map(GeoRef::id).toList();
        BooleanBuilder inScope = new BooleanBuilder();
        if (!countryIds.isEmpty()) inScope.or(area.country.id.in(countryIds));
        if (!placeIds.isEmpty()) inScope.or(area.place.id.in(placeIds));
        return new BooleanBuilder(JPAExpressions.selectOne()
                .from(area)
                .where(area.skipper.id.eq(skipper.id), area.purpose.eq(AreaPurpose.DEPARTURE), inScope)
                .exists());
    }
}
