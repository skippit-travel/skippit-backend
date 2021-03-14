package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.licence.LicenceDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.transform.TransformLicence;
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
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/licences")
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

		List<LicenceDto> licences = licenceService.findAll()
				.stream()
				.map(TransformLicence::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(licences);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dtos Licences to be saved
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<LicenceDto> dtos) {
		logger.info("Admin: Saving licences");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		if ( ListUtils.isEmpty(dtos) ) {
			return ResponseEntity.ok(Collections.emptyList());
		}

		// Save/Update Licences
		List<Licence> licences = dtos
				.stream()
				.map(TransformLicence::fromDto)
				.collect(Collectors.toList());
		licenceService.save(licences);

		// Prepare and send the response
		List<LicenceDto> saved = licenceService
				.findAll()
				.stream()
				.map(TransformLicence::toDto)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id ID of licence to delete
	 * @return Delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		licenceService.delete(id);
		return ResponseEntity.ok("");
	}
}