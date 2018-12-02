package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.language.LanguageService;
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
@RequestMapping(value = "${skipper.rest.base-url}/admin/languages")
public class LanguageRest {
	private Logger logger = LoggerFactory.getLogger(LanguageRest.class);

	private LanguageService languageService;
	private ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param languageService
	 * @param errorMessageService
	 */
	@Autowired
	public LanguageRest(LanguageService languageService, ErrorMessageService errorMessageService) {
		this.languageService = languageService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {
		logger.info("Admin: Fetching all languages");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<Language> languages = languageService.findAll();
		return new ResponseEntity<>(languages, HttpStatus.OK);
	}

	/**
	 * 
	 * @param user
	 * @param languages
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody List<Language> languages) {
		logger.info("Admin: Creating new languages");

//		if ( !RestUtils.isAdmin(user) ) {
//			logger.info("Forbidden action post licences");
//			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
//			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
//		}

		if ( ListUtils.isEmpty(languages) ) {
			return new ResponseEntity<>(languages, HttpStatus.OK);
		}

		// Save/Update Licences
		Iterable<Language> saved = languageService.save(languages);

		// Send the response
		return new ResponseEntity<>(saved, HttpStatus.OK);
	}
}