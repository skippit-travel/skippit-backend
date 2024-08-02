package com.skippit.rest.listings;

import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.model.product.crew.Crew;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.model.base.Status;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/listings/skippers")
public class AdminListingsSkippersRest {
	private final Logger logger = LoggerFactory.getLogger(AdminListingsSkippersRest.class);

	private final CrewService crewService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 */
	@Autowired
	public AdminListingsSkippersRest(CrewService crewService) {
		this.crewService = crewService;
	}

	/**
	 * Get all profiles
	 *
	 * @param user Logged in user
	 * @return List of profiles
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all crew");

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		List<CrewListingDto> profiles = crewService.findAll()
				.stream()
				.map(TransformCrew::toListingDtoMin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(profiles);
	}

    /**
     * Retrieves the crew listing for a specific skipper.
     *
     * @param user      The logged-in user.
     * @param skipperId The ID of the skipper.
     * @return CrewListingDto
     */
    @GetMapping("/{skipperId}")
    public ResponseEntity<CrewListingDto> get(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        if (!user.isAdmin()) {
            return ResponseEntity.notFound().build();
        }

        Crew crew = crewService.findOne(skipperId);
        return ResponseEntity.ok(TransformCrew.toListingDto(crew));
    }

	/**
	 * Approve profile, that is change it's status to ACTIVE
	 *
	 * @param user Logged in user
	 * @param id Profile id to approve
	 * @return Updated profile
	 */
	@PutMapping
	public ResponseEntity<Object> status(@CurrentUser AuthUser user, @RequestParam Long id, @RequestParam Status status) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		var profile = crewService.findOne(id);
		profile.setStatus(status);
		profile = crewService.save(profile);
		return ResponseEntity.ok(TransformCrew.toListingDtoMin(profile));
	}
}
