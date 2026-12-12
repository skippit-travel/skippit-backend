package com.skippit.skipper;

import com.skippit.availability.AvailabilityPredicates;
import com.skippit.booking.BookingPredicates;
import com.skippit.booking.BookingRepository;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.ListUtils;
import com.skippit.common.PageFilters;
import com.skippit.common.Status;
import com.skippit.listing.SkipperListingDto;
import com.skippit.listing.SkipperListingSummaryResponse;
import com.skippit.location.GeoRef;
import com.skippit.location.GeographyService;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import com.skippit.search.SearchFilters;
import com.skippit.search.SearchProductPredicates;
import com.skippit.security.model.AuthUser;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.storage.MediaUrls;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPAExpressions;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkipperService extends AbstractService<Skipper, SkipperRepository> {
    private final MediaUrls mediaUrls;

    @PersistenceContext
    private EntityManager entityManager;

    private final BookingRepository bookingRepository;
    private final SkippitSettingsService skippitSettingsService;
    private final GeographyService geographyService;

    public SkipperService(
            SkipperRepository repo,
            BookingRepository bookingRepository,
            MediaUrls mediaUrls,
            SkippitSettingsService skippitSettingsService,
            GeographyService geographyService) {
        super(repo);
        this.mediaUrls = mediaUrls;
        this.bookingRepository = bookingRepository;
        this.skippitSettingsService = skippitSettingsService;
        this.geographyService = geographyService;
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
        return findById(skipperId).map(skipper -> {
            skipper.setStatus(status);
            if (status != Status.REJECTED) skipper.setRejectionReason(null);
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
        return SkipperListingSummaryResponse.from(skipper);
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

    public Page<SkipperSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        if (!DateUtils.isValidDateRange(searchFilters.getFrom(), searchFilters.getTo(), true)) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QSkipper skipper = QSkipper.skipper;
        BooleanBuilder predicate = new BooleanBuilder();
        predicate.and(skipper.status.eq(Status.ACTIVE));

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
        if (!days.isEmpty()) {
            predicate.and(AvailabilityPredicates.validateMinMaxDays(skipper.availability, days.size()));
            predicate.and(SearchProductPredicates.isAvailableForDates(skipper._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicate.and(BookingPredicates.hasNotBookingForDates(skipper._super, days));
        }

        Page<Skipper> page = SearchProductPredicates.fetchPage(
                entityManager, skipper, predicate, SearchProductPredicates.orderBy(skipper._super, sortArray, days.getFirst(), days.getLast().plusDays(1)), pageable);

        List<Long> skipperIds = page.getContent().stream().map(Skipper::getId).toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForSkippers(skipperIds);

        SkippitSettings settings = skippitSettingsService.settings();
        return page.map(product -> SkipperSearchResultResponse.from(product, days, settings, completedBookings.get(product.getId()), mediaUrls));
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
