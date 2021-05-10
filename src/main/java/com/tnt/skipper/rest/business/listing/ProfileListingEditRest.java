package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.account.business.AccountEditDto;
import com.tnt.skipper.service.listing.ProfileListingFacade;
import com.tnt.skipper.validation.account.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.Serializable;

/**
 * @author TnT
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
			@RequestBody @Validated(AccountEditBioValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile bio, user id: {}", authUser.getId());
		profileListingFacade.editBio(authUser.getId(), dto.getBio());
		return ResponseEntity.ok("");
	}

	@PutMapping("/languages")
	public ResponseEntity<Serializable> editLanguages(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(AccountEditLanguagesValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile languages, user id: {}", authUser.getId());
		profileListingFacade.editLanguages(authUser.getId(), dto.getLanguages());
		return ResponseEntity.ok("");
	}

	@PutMapping("/areas")
	public ResponseEntity<Serializable> editAreas(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(AccountEditAreasValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile working areas, user id: {}", authUser.getId());
		profileListingFacade.editAreas(authUser.getId(), dto.getAreaGroups());
		return ResponseEntity.ok("");
	}

	@PutMapping("/tags")
	public ResponseEntity<Serializable> editTags(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(AccountEditTagsValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile tags, user id: {}", authUser.getId());
		profileListingFacade.editTags(authUser.getId(), dto.getTags());
		return ResponseEntity.ok("");
	}

	@PutMapping("/phone")
	public ResponseEntity<Serializable> editPhone(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(AccountEditPhoneValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile phone, user id: {}", authUser.getId());
		profileListingFacade.editPhone(authUser.getId(), dto.getPhone());
		return ResponseEntity.ok("");
	}

	@PutMapping("/birth")
	public ResponseEntity<Serializable> editBirth(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(AccountEditBirthdateValidation.class) AccountEditDto dto
	) {
		logger.info("Edit profile birthdate, user id: {}", authUser.getId());
		profileListingFacade.editBirth(authUser.getId(), dto.getBirthday());
		return ResponseEntity.ok("");
	}
}
