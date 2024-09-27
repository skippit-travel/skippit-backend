package com.skippit.service.product.crew;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.crew.CrewDto;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.repository.book.BookingRepository;
import com.skippit.repository.product.crew.CrewRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchCrewSpecs;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.ListUtils;
import com.skippit.utils.RepositoryUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(CrewService.SPRING_KEY)
public class CrewService extends AbstractService<Crew, CrewRepository> {
	public static final String SPRING_KEY = "com.skippit.service.crew.CrewService";
	private final Logger logger = LoggerFactory.getLogger(CrewService.class);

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
			CrewAssociationsService crewAssociationsService) {
		super(repo);
        this.bookingRepository = bookingRepository;
		this.crewAssociationsService = crewAssociationsService;
    }

	/**
	 * Search profile listings
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return Page<CrewDto>
	 */
	public Page<CrewDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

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
			specs = specs.and(SearchCrewSpecs.worksInArea(searchFilters.getLocations()));
		}
		if ( !days.isEmpty() ) {
			specs = specs
					.and(SearchCrewSpecs.validateMinMaxDays(days.size()))
                    .and(SearchCrewSpecs.isAvailableForDates(days))
                    .and(SearchCrewSpecs.hasNotBookingForDates(days));
		}

        Page<Crew> crews = getRepo().findAll(specs, pageable);
        List<Long> crewIds = crews.map(Crew::getId).stream().toList();
        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(crewIds);
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");
		return crews.map(crew -> TransformCrew.toDto(crew, days, completedBookings.get(crew.getId()), options));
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
	 *
	 * @param crewId Crew id to fetch
	 * @param days Days to check availability
	 * @return The business crew
	 */
	public Crew getAvailableCrewForDates(Long crewId, List<LocalDate> days) {

		Specification<Crew> specs = Specification
				.where(BaseModelSpecs.<Crew>isActive())
				.and(BaseModelSpecs.withId(crewId))
				.and(SearchCrewSpecs.isAvailableForDates(days));
		Optional<Crew> crew = getRepo().findOne(specs);

		return crew.orElse(null);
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
}
