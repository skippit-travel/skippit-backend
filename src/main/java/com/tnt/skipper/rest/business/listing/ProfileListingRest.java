package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.business.profile.ProfileDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.listing.ProfileListingFacade;
import com.tnt.skipper.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/profile")
public class ProfileListingRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileListingRest.class);

	private final AccountService accountService;
	private final ProfileListingFacade profileListingFacade;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 * @param profileListingFacade ProfileListingFacade
	 */
	public ProfileListingRest(AccountService accountService, ProfileListingFacade profileListingFacade) {
		this.accountService = accountService;
		this.profileListingFacade = profileListingFacade;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		ProfileDto dto = profileListingFacade.get(user.getId());
		return ResponseEntity.ok(dto);
	}

	/**
	 * Step 1 - Basics
	 * @param authUser Logged in user
	 * @param dto Account dto
	 * @return The update basics response
	 */
	@PutMapping
	// TODO: Check status before save to be in state DRAFT. Check it in the saved object instead of the dto
	public ResponseEntity<Object> save(
			@CurrentUser AuthUser authUser,
			@RequestBody @Valid ProfileDto dto
	) {
		logger.info("Save profile, user id: {}", authUser.getId());
		User user = TransformUser.authToUser(authUser);
		profileListingFacade.saveProfile(user, dto);
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Profile status for the logged in user
	 *
	 * @param user Logged in user
	 * @return Status
	 */
	@GetMapping("/status")
	public ResponseEntity<Object> status(@CurrentUser AuthUser user) {
		var profile = accountService.getByUser(user.getId());
		if (profile == null) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body("");
		}

		return ResponseEntity.ok(profile.getStatus());
	}
}
