package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
	private Logger logger = LoggerFactory.getLogger(LicenceRest.class);

	private LicenceService licenceService;
	private ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param licenceService
	 * @param errorMessageService
	 */
	@Autowired
	public LicenceRest(LicenceService licenceService, ErrorMessageService errorMessageService) {
		this.licenceService = licenceService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {
		logger.info("Admin: Fetching all licences");

		if ( !RestUtils.isAdmin(user) ) {
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<Licence> licences = licenceService.findAll();
		return new ResponseEntity<>(licences, HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @param licences
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody List<Licence> licences) {
		logger.info("Admin: Creating new licences");

//		if ( !RestUtils.isAdmin(user) ) {
//			logger.info("Forbidden action post licences");
//			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
//			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
//		}

		if ( ListUtils.isEmpty(licences) ) {
			return new ResponseEntity<>(licences, HttpStatus.OK);
		}

		// Save/Update Licences
		Iterable<Licence> saved = licenceService.save(licences);

		// Send the response
		return new ResponseEntity<>(saved, HttpStatus.OK);
	}
}