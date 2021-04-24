package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.service.listing.ProfileListingFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/profile")
public class ProfileListingEditRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileListingEditRest.class);

	private final ProfileListingFacade profileListingFacade;

	/**
	 * Constructor
	 *
	 * @param profileListingFacade ProfileListingFacade
	 */
	public ProfileListingEditRest(ProfileListingFacade profileListingFacade) {
		this.profileListingFacade = profileListingFacade;
	}

	@PutMapping("/bio")
	public ResponseEntity<Serializable> editBio(
			@CurrentUser AuthUser authUser,
			@RequestBody @Valid AccountDto dto
	) {
		logger.info("Edit profile, user id: {}", authUser.getId());
		profileListingFacade.editBio(authUser.getId(), dto.getBio());
		return ResponseEntity.ok("");
	}
}
