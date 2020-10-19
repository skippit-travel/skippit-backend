package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.service.language.LanguageService;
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
@RequestMapping(value = "${skipper.rest.base-url}/admin/languages")
public class LanguageRest {
	private final Logger logger = LoggerFactory.getLogger(LanguageRest.class);

	private final LanguageService languageService;
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param languageService LanguageService
	 * @param errorMessageService ErrorMessageService
	 */
	@Autowired
	public LanguageRest(LanguageService languageService, ErrorMessageService errorMessageService) {
		this.languageService = languageService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all languages");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<Language> languages = languageService.findAll();
		return ResponseEntity.ok(languages);
	}

	/**
	 * 
	 * @param user Logged in user
	 * @param languages Languages to be saved
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> post(@CurrentUser AuthUser user, @RequestBody List<Language> languages) {
		logger.info("Admin: Creating new languages");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(veDto);
		}

		if ( ListUtils.isEmpty(languages) ) {
			return ResponseEntity.ok(languages);
		}

		// Save/Update Licences
		Iterable<Language> saved = languageService.save(languages);

		// Send the response
		return ResponseEntity.ok(saved);
	}
}