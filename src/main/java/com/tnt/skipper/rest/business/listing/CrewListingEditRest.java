package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.dto.product.crew.CrewListingDto;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.listing.CrewListingFacade;
import com.tnt.skipper.validation.product.crew.*;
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
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/crew")
public class CrewListingEditRest {
	private final Logger logger = LoggerFactory.getLogger(CrewListingEditRest.class);

	private final CrewListingFacade crewListingFacade;

	/**
	 * Constructor
	 *
	 * @param crewListingFacade CrewListingFacade
	 */
	public CrewListingEditRest(CrewListingFacade crewListingFacade) {
		this.crewListingFacade = crewListingFacade;
	}

	@PutMapping("/bio")
	public ResponseEntity<Serializable> editBio(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditBioValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew bio, user id: {}", authUser.getId());
		crewListingFacade.editBio(authUser.getId(), dto.getBio());
		return ResponseEntity.ok("");
	}

	@PutMapping("/languages")
	public ResponseEntity<Serializable> editLanguages(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditLanguagesValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew languages, user id: {}", authUser.getId());
		crewListingFacade.editLanguages(authUser.getId(), dto.getLanguages());
		return ResponseEntity.ok("");
	}

	@PutMapping("/areas")
	public ResponseEntity<Serializable> editAreas(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditAreasValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew working areas, user id: {}", authUser.getId());
		crewListingFacade.editAreas(authUser.getId(), dto.getAreaGroups());
		return ResponseEntity.ok("");
	}

	@PutMapping("/tags")
	public ResponseEntity<Serializable> editTags(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditTagsValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew tags, user id: {}", authUser.getId());
		crewListingFacade.editTags(authUser.getId(), dto.getTags());
		return ResponseEntity.ok("");
	}

	@PutMapping("/phone")
	public ResponseEntity<Serializable> editPhone(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditPhoneValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew phone, user id: {}", authUser.getId());
		crewListingFacade.editPhone(authUser.getId(), dto.getPhone());
		return ResponseEntity.ok("");
	}

	@PutMapping("/birth")
	public ResponseEntity<Serializable> editBirth(
			@CurrentUser AuthUser authUser,
			@RequestBody @Validated(CrewEditBirthdateValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew birthdate, user id: {}", authUser.getId());
		crewListingFacade.editBirth(authUser.getId(), dto.getBirthday());
		return ResponseEntity.ok("");
	}
}
