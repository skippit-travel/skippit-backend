package com.skippit.rest.listings;

import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import com.skippit.validation.groups.product.crew.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listings/skippers/{id}")
public class SkippersListingEditRest {
	private final Logger logger = LoggerFactory.getLogger(SkippersListingEditRest.class);

	private final SkippersListingFacade skippersListingFacade;

	/**
	 * Constructor
	 *
	 * @param skippersListingFacade CrewListingFacade
	 */
	public SkippersListingEditRest(SkippersListingFacade skippersListingFacade) {
		this.skippersListingFacade = skippersListingFacade;
	}

	@PutMapping("/bio")
	public ResponseEntity<Void> editBio(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditBioValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew bio, user id: {}", authUser.getId());
		boolean didSave = skippersListingFacade.editBio(id, authUser.getId(), dto.getBio());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
		return ResponseEntity.ok().build();
	}

	@PutMapping("/languages")
	public ResponseEntity<Serializable> editLanguages(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditLanguagesValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew languages, user id: {}", authUser.getId());
		boolean didSave = skippersListingFacade.editLanguages(id, authUser.getId(), dto.getLanguages());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
	}

	@PutMapping("/regions")
	public ResponseEntity<Serializable> editRegions(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditRegionsValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew working areas, user id: {}", authUser.getId());
//        boolean didSave = skippersListingFacade.editAreas(id, authUser.getId(), dto.getAreaGroups());
        boolean didSave = skippersListingFacade.editRegions(id, authUser.getId(), dto.getRegions());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
	}

	@PutMapping("/tags")
	public ResponseEntity<Serializable> editTags(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditTagsValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew tags, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editTags(id, authUser.getId(), dto.getTags());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
	}

	@PutMapping("/phone")
	public ResponseEntity<Serializable> editPhone(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditPhoneValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew phone, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editPhone(id, authUser.getId(), dto.getPhone());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
	}

	@PutMapping("/birth")
	public ResponseEntity<Serializable> editBirth(
			@CurrentUser AuthUser authUser,
            @PathVariable Long id,
			@RequestBody @Validated(CrewEditBirthdateValidation.class) CrewListingDto dto
	) {
		logger.info("Edit crew birthdate, user id: {}", authUser.getId());
        boolean didSave = skippersListingFacade.editBirth(id, authUser.getId(), dto.getBirthday());
        if (!didSave) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok().build();
	}
}
