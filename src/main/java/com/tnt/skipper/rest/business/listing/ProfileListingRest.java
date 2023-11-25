package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.dto.business.profile.CrewListingTeaserDto;
import com.tnt.skipper.dto.business.profile.ProfileCreateDto;
import com.tnt.skipper.dto.business.profile.ProfileQualificationDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.account.assoc.AccountQualificationAssoc;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.listing.CrewListingFacade;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.transform.TransformProfileQualification;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/profile")
public class ProfileListingRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileListingRest.class);

	private final ErrorService errorService;
	private final AccountService accountService;
	private final CrewListingFacade crewListingFacade;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 * @param crewListingFacade ProfileListingFacade
	 */
	public ProfileListingRest(ErrorService errorService, AccountService accountService, CrewListingFacade crewListingFacade) {
		this.errorService = errorService;
		this.accountService = accountService;
		this.crewListingFacade = crewListingFacade;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		ProfileCreateDto dto = crewListingFacade.get(user.getId());
		return ResponseEntity.ok(dto);
	}

    /**
     * Get a crew listing teaser
     *
     * @param user AuthUser
     * @return CrewListingTeaserDto
     */
    @GetMapping("/teaser")
    public ResponseEntity<CrewListingTeaserDto> getTeaser(@CurrentUser AuthUser user) {
        CrewListingTeaserDto dto = crewListingFacade.getTeaser(user.getId());
        return ResponseEntity.ok(dto);
    }

	/**
	 * Save profile draft
	 *
	 * @param authUser Logged in user
	 * @param dto Account dto
	 * @return The update basics response
	 */
	@PutMapping
	public ResponseEntity<Object> saveDraft(
			@CurrentUser AuthUser authUser,
			@RequestBody ProfileCreateDto dto
	) {
		logger.info("Save profile, user id: {}", authUser.getId());
		crewListingFacade.saveDraft(authUser.getId(), dto);
		return ResponseEntity.ok().build();
	}

	/**
	 * Submit for review
	 *
	 * @param authUser Logged in user
	 * @param dto Account dto
	 * @return The update basics response
	 */
	@PostMapping
	public ResponseEntity<Object> submitForReview(
			@CurrentUser AuthUser authUser,
			@RequestBody @Valid ProfileCreateDto dto
	) {
		logger.info("Save profile, user id: {}", authUser.getId());
		Set<ConstraintViolation<ProfileCreateDto>> violations = crewListingFacade.submitForReview(authUser.getId(), dto);
		if (!violations.isEmpty()) {
			var allErrorsDto = new ValidationErrorDto();
			allErrorsDto.addAll(
				violations
					.stream()
					.map(violation -> errorService.getError(violation.getMessageTemplate()))
					.toList()
			);

			return ResponseEntity
					.status(HttpStatus.NOT_ACCEPTABLE)
					.body(allErrorsDto);
		}
		return ResponseEntity.ok(HttpStatus.OK);
	}

    /**
     * Add qualification to account
     *
     * @param user Logged in user
     * @param file Qualification photo to be uploaded
     * @param meta Qualification photo metadata
     * @param other Other property of AccountQualificationAssoc
     * @param qualification Qualification property of AccountQualificationAssoc
     * @return List<ProfileQualificationDto>
     * @throws IOException Serialization or file write exception
     */
    @PostMapping("/qualifications")
    public ResponseEntity<List<ProfileQualificationDto>> addQualification(
            @CurrentUser AuthUser user,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String meta,
            @RequestParam(required = false) String other,
            @RequestParam(required = false) Long qualification
    ) throws IOException {
        Set<AccountQualificationAssoc> qualifications = crewListingFacade.addQualification(user.getId(), file, meta, qualification, other);
        return ResponseEntity.ok(
            qualifications.stream()
                .map(TransformProfileQualification::toDto)
                .toList()
        );
    }

    /**
     * Delete qualification from account by id
     *
     * @param user Logged in user
     * @param id Qualification id to delete
     * @return void
     */
    @DeleteMapping("/qualifications/{id}")
    public ResponseEntity<Serializable> deleteQualification(@CurrentUser AuthUser user, @PathVariable Long id) {
        crewListingFacade.deleteQualification(user.getId(), id);
        return ResponseEntity
                .ok()
                .build();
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
