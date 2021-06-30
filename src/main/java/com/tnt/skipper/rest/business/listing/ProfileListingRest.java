package com.tnt.skipper.rest.business.listing;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.business.profile.ProfileCreateDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.listing.ProfileListingFacade;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.transform.TransformUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/listing/profile")
public class ProfileListingRest {
	private final Logger logger = LoggerFactory.getLogger(ProfileListingRest.class);

	private final ErrorService errorService;
	private final AccountService accountService;
	private final ProfileListingFacade profileListingFacade;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 * @param profileListingFacade ProfileListingFacade
	 */
	public ProfileListingRest(ErrorService errorService, AccountService accountService, ProfileListingFacade profileListingFacade) {
		this.errorService = errorService;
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
		ProfileCreateDto dto = profileListingFacade.get(user.getId());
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
		var user = TransformUser.authToUser(authUser);
		var profile = profileListingFacade.saveDraft(user, dto);
		if (profile == null) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}
		return ResponseEntity.ok(HttpStatus.OK);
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
		var user = TransformUser.authToUser(authUser);
		Set<ConstraintViolation<ProfileCreateDto>> violations = profileListingFacade.submitForReview(user, dto);
		if (!violations.isEmpty()) {
			var allErrorsDto = new ValidationErrorDto();
			allErrorsDto.addAll(
				violations
					.stream()
					.map(violation -> errorService.getError(violation.getMessageTemplate()))
					.collect(Collectors.toList())
			);

			return ResponseEntity
					.status(HttpStatus.NOT_ACCEPTABLE)
					.body(allErrorsDto);
		}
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
