package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.listing.ProfileListingFacade;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/profile")
public class ProfileListingRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileListingRest.class);

	private final ProfileListingFacade profileListingFacade;

	/**
	 * Constructor
	 *
	 * @param profileListingFacade ProfileListingFacade
	 */
	public ProfileListingRest(ProfileListingFacade profileListingFacade) {
		this.profileListingFacade = profileListingFacade;
	}

	/**
	 * Step 1 - Basics
	 * @param authUser Logged in user
	 * @param dto Account dto
	 * @return The update basics response
	 */
	@PutMapping
	public ResponseEntity<Object> save(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated({ BusinessAccountBasicsValidation.class }) BusinessAccountDto dto
	) {
		logger.info("Save profile, user id: {}", authUser.getId());
		User user = TransformUser.authToUser(authUser);
		profileListingFacade.saveProfile(user, dto);
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
