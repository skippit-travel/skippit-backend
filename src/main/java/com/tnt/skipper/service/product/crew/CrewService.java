package com.tnt.skipper.service.product.crew;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.dto.product.crew.CrewTeaserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import com.tnt.skipper.repository.product.crew.CrewRepository;
import com.tnt.skipper.repository.product.crew.assoc.UserCrewAssocRepository;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import com.tnt.skipper.specifications.search.SearchCrewSpecs;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RepositoryUtils;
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
import java.util.List;
import java.util.Optional;

/**
 * @author TnT
 */
@Service(CrewService.SPRING_KEY)
public class CrewService extends AbstractService<Crew, CrewRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.crew.CrewService";
	private final Logger logger = LoggerFactory.getLogger(CrewService.class);

	private final UserCrewAssocRepository userCrewAssocRepo;
	private final CrewAssociationsService crewAssociationsService;


	/**
	 * Constructor
	 *
	 * @param repo CrewRepository
	 * @param userCrewAssocRepo UserCrewAssocRepository
	 * @param crewAssociationsService CrewAssociationsService
	 */
	@Autowired
	public CrewService(
			CrewRepository repo,
			UserCrewAssocRepository userCrewAssocRepo,
			CrewAssociationsService crewAssociationsService
	) {
		super(repo);
		this.userCrewAssocRepo = userCrewAssocRepo;
		this.crewAssociationsService = crewAssociationsService;
	}

	/**
	 * Search profile listings
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The search result
	 */
	public Page<CrewTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

		Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));

		List<LocalDate> days = DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo());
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

		return getRepo()
				.findAll(specs, pageable)
				.map(crew -> TransformCrew.toTeaser(crew, days));
	}

	/**
	 *
	 * @param id Business crew id to fetch
	 * @return The business crew
	 */
	public Crew getActiveById(Long id) {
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
	 * Find crew by user id
     *
	 * @param userId Long
	 * @return Crew
	 */
	public Crew findByUser(Long userId) {
		UserCrewAssoc assoc = userCrewAssocRepo.findByUserId(userId);
		if ( assoc == null ) return null;
		return assoc.getCrew();
	}

    /**
     * Find all crews by user id
     *
     * @param userId Long
     * @return List<Crew>
     */
    public Page<Crew> findAllByUser(Long userId, Pageable pageable) {
        return userCrewAssocRepo.findAllByUserIdAndCrewStatusNot(userId, Status.DELETED, pageable)
                .map(UserCrewAssoc::getCrew);
    }

    /**
     * Find crew by user and crew id
     *
     * @param userId User id
     * @param crewId Crew id
     * @return Optional<Crew>
     */
    public Optional<Crew> findByUserAndCrew(Long userId, Long crewId) {
        return userCrewAssocRepo.findByUserIdAndCrewIdAndCrewStatusNot(userId, crewId, Status.DELETED)
                .map(UserCrewAssoc::getCrew);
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
        return userCrewAssocRepo.findByUserIdAndCrewIdAndCrewStatusNot(user.getId(), crewId, Status.DELETED)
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
		userCrewAssocRepo.deleteAllByCrewId(crewId);
		getRepo().markDeleted(crewId);
	}

    /**
     * Deletes the crew associated with the given userId and crewId.
     * This method marks the crew as deleted in the database by updating the status field to "DELETED".
     *
     * @param userId The ID of the user associated with the crew
     * @param skipperId The ID of the skipper to be deleted
     * @return The number of rows affected in the database (should be 1 if successful)
     */
    public int deleteCrew(Long userId, Long skipperId) {
        return getRepo().markDeletedByUserAndCrewId(TransformUser.get(userId), skipperId);
    }
}
