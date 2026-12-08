package com.skippit.service.product.crew;

import com.skippit.service.file.storage.MediaUrls;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.SubQueryExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.PathBuilderFactory;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.crew.CrewDto;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.QCrew;
import com.skippit.repository.book.BookingRepository;
import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.specifications.BookingSpecification;
import com.skippit.specifications.availability.AvailabilitySpecification;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.ListUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.Querydsl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CrewService extends AbstractService<Crew, CrewRepository> {
    private final MediaUrls mediaUrls;

    @PersistenceContext
    private EntityManager entityManager;

    private final BookingRepository bookingRepository;
    private final SkippitSettingsService skippitSettingsService;

    public CrewService(
            CrewRepository repo,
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

    public Page<Crew> findAllByUser(Long userId, Pageable pageable) {
        return getRepo().findAllByUserIdAndStatusNot(userId, Status.DELETED, pageable);
    }

    public long findAllByUserCount(Long userId) {
        return getRepo().countByUserIdAndStatusNot(userId, Status.DELETED);
    }

    public Optional<Crew> findByUserAndCrew(Long userId, Long crewId) {
        return getRepo().findByIdAndUserIdAndStatusNot(crewId, userId, Status.DELETED);
    }

    public boolean isOwner(AuthUser user, Long crewId) {
        if ( user == null ) {
            return false;
        }
        return getRepo().findByIdAndUserIdAndStatusNot(crewId, user.getId(), Status.DELETED)
                .isPresent();
    }

    public Optional<Crew> findVisibleTo(AuthUser user, Long crewId) {
        return findById(crewId)
                .filter(crew -> crew.anyStatus(Status.ACTIVE)
                        || (crew.anyStatus(Status.PENDING, Status.DRAFT, Status.HIDDEN) && isOwner(user, crewId)));
    }

    public int deleteAllForUser(Long userId) {
        return getRepo().markDeletedByUserId(userId);
    }

    public int deleteCrew(Long skipperId, Long userId) {
        return getRepo().markDeletedByIdAndUserId(skipperId, userId);
    }

    public Page<CrewDto> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        if (!DateUtils.isValidDateRange(searchFilters.getFrom(), searchFilters.getTo(), true)) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QCrew crew = QCrew.crew;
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
            predicate.and(AvailabilitySpecification.validateMinMaxDays(crew.availability, days.size()));
            predicate.and(SearchProductSpecs.isAvailableForDates(crew._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicate.and(BookingSpecification.hasNotBookingForDates(crew._super, days));
        }

        QCrew qCrew = QCrew.crew;
        List<OrderSpecifier<?>> orderSpecifiers = new ArrayList<>();
        for (String sort : sortArray) {
            String[] parts = sort.split(":");

            String property = parts[0].trim();
            Order direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("ASC") ? Order.ASC : Order.DESC;

            if (property.equals("insertedAt")) {
                orderSpecifiers.add(new OrderSpecifier<>(direction, qCrew.insertedAt));
            }
            else if (property.equals("price")) {
                QAvailabilityDate qAvailabilityDate = QAvailabilityDate.availabilityDate;

                BooleanBuilder wherePredicates = new BooleanBuilder();
                wherePredicates.and(qAvailabilityDate.availability.product.id.eq(qCrew.id));
                wherePredicates.and(
                    days.stream()
                        .map(qAvailabilityDate.date::eq)
                        .reduce(new BooleanBuilder(), BooleanBuilder::or, BooleanBuilder::or)
                );

                SubQueryExpression<Integer> totalPriceSubquery = JPAExpressions
                        .select(qAvailabilityDate.amount.sum())
                        .from(qAvailabilityDate)
                        .where(wherePredicates);

                orderSpecifiers.add(new OrderSpecifier<>(
                        direction,
                        Expressions.numberTemplate(Integer.class, "({0})", totalPriceSubquery),
                        OrderSpecifier.NullHandling.NullsLast
                ));
            }
        }

        JPAQuery<Crew> query = new JPAQuery<>(entityManager);
        query.select(crew)
                .from(crew)
                .where(predicate)
                .orderBy(orderSpecifiers.toArray(new OrderSpecifier[0]))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        Querydsl querydsl = new Querydsl(entityManager, (new PathBuilderFactory()).create(Crew.class));
        long total = querydsl.applyPagination(pageable, query).fetchCount();

        List<Crew> resultList = query.fetch();

        List<Long> crewIds = resultList.stream().map(Crew::getId).toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(crewIds);
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");

        SkippitSettings settings = skippitSettingsService.settings();
        List<CrewDto> dtoList = resultList.stream()
                .map(product -> TransformCrew.toDto(product, days, settings, completedBookings.get(product.getId()), options, mediaUrls))
                .toList();

        return new PageImpl<>(dtoList, pageable, total);
    }
}
