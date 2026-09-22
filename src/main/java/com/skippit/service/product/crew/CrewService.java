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
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.QCrew;
import com.skippit.repository.book.BookingRepository;
import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.specifications.BookingSpecification;
import com.skippit.specifications.availability.AvailabilitySpecification;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchCrewSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.ListUtils;
import com.skippit.utils.RepositoryUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.Querydsl;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(CrewService.SPRING_KEY)
public class CrewService extends AbstractService<Crew, CrewRepository> {
    private final MediaUrls mediaUrls;

	public static final String SPRING_KEY = "com.skippit.service.crew.CrewService";
	private final Logger logger = LoggerFactory.getLogger(CrewService.class);

    @PersistenceContext
    private EntityManager entityManager;

    private final BookingRepository bookingRepository;
	private final CrewAssociationsService crewAssociationsService;


    /**
	 * Constructor
	 *
	 * @param repo CrewRepository
     * @param bookingRepository BookingRepository
	 * @param crewAssociationsService CrewAssociationsService
	 */
	@Autowired
	public CrewService(
			CrewRepository repo,
            BookingRepository bookingRepository,
			CrewAssociationsService crewAssociationsService, MediaUrls mediaUrls) {
		super(repo);
        this.mediaUrls = mediaUrls;
        this.bookingRepository = bookingRepository;
		this.crewAssociationsService = crewAssociationsService;
    }

    /**
     * Retrieves the completed booking counts for crews.
     *
     * @param crewIds The crew ids for which to retrieve the counts
     * @return Map<Long, Integer>
     */
    public Map<Long, Integer> getCompletedBookingCountsForCrews(List<Long> crewIds) {
        return bookingRepository
            .getCompletedBookingCountsForProducts(crewIds, LocalDate.now(ZoneOffset.UTC))
            .stream().collect(Collectors.toMap(
                    row -> ((Number) row[0]).longValue(),
                    row -> ((Number) row[1]).intValue()
            ));
    }

    /**
	 *
	 * @param id Business crew id to fetch
	 * @return The business crew
	 */
	public Optional<Crew> getActiveById(Long id) {
		return getRepo().findOneByIdAndStatus(id, Status.ACTIVE);
	}

    /**
     * Find all skippers by user id
     *
     * @param userId Long
     * @return List<Crew>
     */
    public Page<Crew> findAllByUser(Long userId, Pageable pageable) {
        return getRepo().findAllByUserIdAndStatusNot(userId, Status.DELETED, pageable);
    }

    /**
     * Count of all skippers associated with a user.
     *
     * @param userId The ID of the user.
     * @return long
     */
    public long findAllByUserCount(Long userId) {
        return getRepo().countByUserIdAndStatusNot(userId, Status.DELETED);
    }

    /**
     * Find crew by user and crew id
     *
     * @param userId User id
     * @param crewId Crew id
     * @return Optional<Crew>
     */
    public Optional<Crew> findByUserAndCrew(Long userId, Long crewId) {
        return getRepo().findByIdAndUserIdAndStatusNot(crewId, userId, Status.DELETED);
    }

	/**
	 *
	 * @param user Logged in user
	 * @param crewId Profile id to check if {@param user} is the owner
	 * @return Is owner?
	 */
	public boolean isOwner(AuthUser user, Long crewId) {
		if ( user == null ) {
            return false;
        }
        return getRepo().findByIdAndUserIdAndStatusNot(crewId, user.getId(), Status.DELETED)
                .isPresent();
	}

	/**
	 * 1. Delete crew associations
	 * 2. Delete user - crew association
	 * 3. Delete crew
	 *
	 * @param crewId The crew to be deleted
	 */
	public void deleteCrew(Long crewId) {
		crewAssociationsService.deleteAssociations(crewId);
		getRepo().markDeleted(crewId);
	}

    /**
     * Deletes the crew associated with the given userId and crewId.
     * This method marks the crew as deleted in the database by updating the status field to "DELETED".
     *
     * @param skipperId The ID of the skipper to be deleted
     * @param userId The ID of the user associated with the crew
     * @return The number of rows affected in the database (should be 1 if successful)
     */
    public int deleteCrew(Long skipperId, Long userId) {
        return getRepo().markDeletedByIdAndUserId(skipperId, userId);
    }

    /**
     * Searches for crew members based on the provided search filters, pagination settings,
     * and sorting criteria. Returns a paginated result set of crew details.
     *
     * @param searchFilters the filters to apply for the search, including types, licence types, languages,
     *                      locations, and date ranges
     * @param pageFilters the pagination settings, including the page number and page size
     * @param sortArray an array of sorting criteria, with each entry specified in the format "property:direction"
     *                  where "property" is the field to sort by and "direction" is either "ASC" or "DESC"
     * @return Page<CrewDto>
     */
    public Page<CrewDto> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {

        if (!DateUtils.isValidDateRange(searchFilters.getFrom(), searchFilters.getTo(), true)) {
            return Page.empty();
        }

//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sortArray));
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QCrew crew = QCrew.crew;
        BooleanBuilder predicate = new BooleanBuilder(); // Use BooleanBuilder to construct dynamic predicates
        predicate.and(crew.status.eq(Status.ACTIVE));

        if (!ListUtils.isEmpty(searchFilters.getTypes())) {
            predicate.and(crew.types.any().in(searchFilters.getTypes())); // SearchCrewSpecs.hasTypes()
        }
        if (!ListUtils.isEmpty(searchFilters.getLicenceTypes())) {
            predicate.and(crew.licenceTypes.any().in(searchFilters.getLicenceTypes())); // SearchCrewSpecs.hasLicenceTypes()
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

        // Calculate sorting
        QCrew qCrew = QCrew.crew;
        List<OrderSpecifier<?>> orderSpecifiers = new ArrayList<>();
        for (String sort : sortArray) {
            String[] parts = sort.split(":");

            String property = parts[0].trim();
            Order direction = parts[1].trim().equalsIgnoreCase("ASC") ? Order.ASC : Order.DESC;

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

        // Do the query
        JPAQuery<Crew> query = new JPAQuery<>(entityManager);
        query.select(crew)
                .from(crew)
                .where(predicate)
                .orderBy(orderSpecifiers.toArray(new OrderSpecifier[0])) // Add sorting
                .offset(pageable.getOffset()) // Add pagination
                .limit(pageable.getPageSize()); // Add pagination

        Querydsl querydsl = new Querydsl(entityManager, (new PathBuilderFactory()).create(Crew.class));
        long total = querydsl.applyPagination(pageable, query).fetchCount();

        List<Crew> resultList = query.fetch();

        List<Long> crewIds = resultList.stream().map(Crew::getId).toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(crewIds);
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");

        List<CrewDto> dtoList = resultList.stream()
                .map(product -> TransformCrew.toDto(product, days, completedBookings.get(product.getId()), options, mediaUrls))
                .toList();

        return new PageImpl<>(dtoList, pageable, total);
    }

    /**
     * Search profile listings
     *
     * @param searchFilters Search filters
     * @param pageFilters Page filters
     * @return Page<CrewDto>
     */
    @Deprecated
    public Page<CrewDto> searchOld(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

        if (!DateUtils.isValidDateRange(searchFilters.getFrom(), searchFilters.getTo(), true)) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));
        Specification<Crew> specs = Specification.where(BaseModelSpecs.isActive());
        if ( !ListUtils.isEmpty(searchFilters.getTypes()) ) {
            specs = specs.and(SearchCrewSpecs.hasTypes(searchFilters.getTypes()));
        }
        if ( !ListUtils.isEmpty(searchFilters.getLicenceTypes()) ) {
            specs = specs.and(SearchCrewSpecs.hasLicenceTypes(searchFilters.getLicenceTypes()));
        }
        if ( !ListUtils.isEmpty(searchFilters.getLanguages()) ) {
            specs = specs.and(SearchCrewSpecs.speaks(searchFilters.getLanguages()));
        }
        if ( !ListUtils.isEmpty(searchFilters.getLocations()) ) {
//            specs = specs.and(SearchCrewSpecs.worksInArea(searchFilters.getLocations()));
            specs = specs.and(SearchCrewSpecs.worksInRegionOrLocation(searchFilters.getLocations()));
        }
        if ( !days.isEmpty() ) {
            specs = specs
                    .and(SearchProductSpecs.validateMinMaxDays(days.size()))
                    .and(SearchProductSpecs.isAvailableForDates(days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()))
                    .and(SearchProductSpecs.hasNotBookingForDates(days));
        }

//        specs.and(SearchProductSpecs.withComputedPriceSorting(Sort.Direction.ASC));

        Page<Crew> crews = getRepo().findAll(specs, pageable);
//        Page<Crew> crews = findWithSort(specs, pageable);

        List<Long> crewIds = crews.map(Crew::getId).stream().toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(crewIds);
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");
        return crews.map(crew -> TransformCrew.toDto(crew, days, completedBookings.get(crew.getId()), options, mediaUrls));
    }
}
