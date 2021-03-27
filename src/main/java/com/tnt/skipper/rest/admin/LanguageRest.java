package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.language.LanguageDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.transform.TransformLanguage;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/languages")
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
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		List<LanguageDto> languages = languageService.findAll()
				.stream()
				.map(TransformLanguage::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(languages);
	}

	/**
	 * 
	 * @param user Logged in user
	 * @param dtos Languages to be saved
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<LanguageDto> dtos) {
		logger.info("Admin: Creating new languages");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		if ( !ListUtils.isEmpty(dtos) ) {
			List<Language> toBeSaved = dtos.stream()
					.map(TransformLanguage::fromDtoAdmin)
					.collect(Collectors.toList());
			languageService.save(toBeSaved);
		}

		List<LanguageDto> saved = languageService.findAll()
				.stream()
				.map(TransformLanguage::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id ID of language to delete
	 * @return Delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		languageService.delete(id);
		return ResponseEntity.ok("");
	}
}