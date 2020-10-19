package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/admin/licences")
public class LicenceRest {
	private final Logger logger = LoggerFactory.getLogger(LicenceRest.class);

	private final LicenceService licenceService;
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param licenceService LicenceService
	 * @param errorMessageService ErrorMessageService
	 */
	@Autowired
	public LicenceRest(LicenceService licenceService, ErrorMessageService errorMessageService) {
		this.licenceService = licenceService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all licences");

		if ( !RestUtils.isAdmin(user) ) {
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<Licence> licences = licenceService.findAll();
		return ResponseEntity.ok(licences);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param licences Licences to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser user, @RequestBody List<Licence> licences) {
		logger.info("Admin: Creating new licences");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(veDto);
		}

		if ( ListUtils.isEmpty(licences) ) {
			return ResponseEntity.ok(licences);
		}

		// Save/Update Licences
		Iterable<Licence> saved = licenceService.save(licences);

		// Send the response
		return ResponseEntity.ok(saved);
	}
}