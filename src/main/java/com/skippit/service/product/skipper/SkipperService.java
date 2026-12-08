package com.skippit.service.product.skipper;

import com.skippit.service.file.storage.MediaUrls;

import com.querydsl.core.BooleanBuilder;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.skipper.SkipperListingDto;
import com.skippit.dto.product.skipper.SkipperListingSummaryResponse;
import com.skippit.dto.product.skipper.SkipperProfileResponse;
import com.skippit.dto.product.skipper.SkipperSearchResultResponse;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.base.Status;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.QSkipper;
import com.skippit.predicates.AvailabilityPredicates;
import com.skippit.predicates.BookingPredicates;
import com.skippit.predicates.SearchProductPredicates;
import com.skippit.repository.book.BookingRepository;
import com.skippit.repository.product.skipper.SkipperRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.transform.product.skipper.TransformSkipper;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.ListUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public SkipperService(
            SkipperRepository repo,
            BookingRepository bookingRepository,
            MediaUrls mediaUrls,
            SkippitSettingsService skippitSettingsService) {
        super(repo);
        this.mediaUrls = mediaUrls;
        this.bookingRepository = bookingRepository;
        this.skippitSettingsService = skippitSettingsService;
    }

    public Map<Long, Integer> getCompletedBookingCountsForCrews(List<Long> crewIds) {
        return bookingRepository
            .getCompletedBookingCountsForProducts(crewIds, LocalDate.now(ZoneOffset.UTC))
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

    public Optional<Skipper> findByUserAndCrew(Long userId, Long crewId) {
        return repo.findByIdAndUserIdAndStatusNot(crewId, userId, Status.DELETED);
    }

    public boolean isOwner(AuthUser user, Long crewId) {
        if ( user == null ) {
            return false;
        }
        return repo.findByIdAndUserIdAndStatusNot(crewId, user.getId(), Status.DELETED)
                .isPresent();
    }

    @Transactional(readOnly = true)
    public Optional<SkipperProfileResponse> findProfileVisibleTo(AuthUser user, Long crewId) {
        return findById(crewId)
                .filter(crew -> crew.anyStatus(Status.ACTIVE)
                        || (crew.anyStatus(Status.PENDING, Status.DRAFT, Status.HIDDEN) && isOwner(user, crewId)))
                .map(crew -> SkipperProfileResponse.from(
                        crew, getCompletedBookingCountsForCrews(List.of(crew.getId())).get(crew.getId()), mediaUrls));
    }

    @Transactional(readOnly = true)
    public List<SkipperListingSummaryResponse> findAllSummaries() {
        return repo.findAll()
                .stream()
                .map(SkipperListingSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SkipperListingDto> findAdminListing(Long crewId) {
        return findById(crewId).map(crew -> TransformSkipper.toAdminListingDto(crew, mediaUrls));
    }

    public Optional<SkipperListingSummaryResponse> changeStatus(Long crewId, Status status) {
        return findById(crewId).map(crew -> {
            crew.setStatus(status);
            return SkipperListingSummaryResponse.from(crew);
        });
    }

    public int deleteAllForUser(Long userId) {
        return repo.markDeletedByUserId(userId);
    }

    public int deleteCrew(Long skipperId, Long userId) {
        return repo.markDeletedByIdAndUserId(skipperId, userId);
    }

    public Page<SkipperSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        if (!DateUtils.isValidDateRange(searchFilters.getFrom(), searchFilters.getTo(), true)) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QSkipper crew = QSkipper.skipper;
        BooleanBuilder predicate = new BooleanBuilder();
        predicate.and(crew.status.eq(Status.ACTIVE));

        if (!ListUtils.isEmpty(searchFilters.getTypes())) {
            predicate.and(crew.types.any().in(searchFilters.getTypes()));
        }
        if (!ListUtils.isEmpty(searchFilters.getLicenceTypes())) {
            predicate.and(crew.licenceTypes.any().in(searchFilters.getLicenceTypes()));
        }
        if (!ListUtils.isEmpty(searchFilters.getLanguages())) {
            predicate.and(crew.languages.any().code.in(searchFilters.getLanguages()));
        }
        if (!ListUtils.isEmpty(searchFilters.getLocations())) {
            BooleanBuilder regionFilters = new BooleanBuilder()
                .or(crew.regions.any().code.in(searchFilters.getLocations()))
                .or(crew.regions.any().locations.any().code.in(searchFilters.getLocations()));
            predicate.and(regionFilters);
        }
        if (!days.isEmpty()) {
            predicate.and(AvailabilityPredicates.validateMinMaxDays(crew.availability, days.size()));
            predicate.and(SearchProductPredicates.isAvailableForDates(crew._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicate.and(BookingPredicates.hasNotBookingForDates(crew._super, days));
        }

        Page<Skipper> page = SearchProductPredicates.fetchPage(
                entityManager, crew, predicate, SearchProductPredicates.orderBy(crew._super, sortArray, days), pageable);

        List<Long> crewIds = page.getContent().stream().map(Skipper::getId).toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(crewIds);

        SkippitSettings settings = skippitSettingsService.settings();
        return page.map(product -> SkipperSearchResultResponse.from(product, days, settings, completedBookings.get(product.getId()), mediaUrls));
    }
}
