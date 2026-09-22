package com.skippit.rest.product;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewDto;
import com.skippit.dto.product.crew.UserInfoDto;
import com.skippit.model.base.Status;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.crew.TransformCrew;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/product/crew")
public class CrewRest {
    private final MediaUrls mediaUrls;


	private final CrewService crewService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 */
	@Autowired
	public CrewRest(CrewService crewService, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
		this.crewService = crewService;
	}

	/**
	 * Fetch skipper profile by id
	 *
	 * @param id The id of the profile to fetch
	 * @return The found profile
	 */
	@GetMapping(value = "/{id}")
	public ResponseEntity<CrewDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {
		var crew = crewService.findOne(id);
		if ( crew == null ) {
			return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.build();
		}

        var completedTrips = crewService.getCompletedBookingCountsForCrews(Collections.singletonList(crew.getId())).get(crew.getId());
        var options = TransformOptions.of(TransformCrew.SKIPPER_PROFILE);
        var skipper = TransformCrew.toDto(crew, completedTrips, options, mediaUrls);

		if (crew.anyStatus(Status.ACTIVE)) {
			return ResponseEntity.ok(skipper);
		}

		var isOwner = crewService.isOwner(user, id);
		if (isOwner && crew.anyStatus(Status.PENDING, Status.DRAFT, Status.HIDDEN)) {
			return ResponseEntity.ok(skipper);
		}

		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.build();
	}

	/**
	 * Get user info for profile viewing
	 *
	 * @param user Logged in user
	 * @param id The viewing profile id
	 * @return User info for profile
	 */
	@GetMapping(value = "/{id}/me-info")
	public ResponseEntity<Object> getMeInfo(@CurrentUser AuthUser user, @PathVariable Long id) {
		var isOwner = crewService.isOwner(user, id);
		var userInfo = UserInfoDto.builder()
				.isOwner(isOwner)
				.build();
		return ResponseEntity.ok(userInfo);
	}
}
