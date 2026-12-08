package com.skippit.rest.admin;

import com.skippit.dto.language.LanguageDto;
import com.skippit.model.language.Language;
import com.skippit.service.language.LanguageService;
import com.skippit.transform.TransformLanguage;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

	/**
	 * Constructor
	 *
	 * @param languageService LanguageService
	 */
	@Autowired
	public LanguageRest(LanguageService languageService) {
		this.languageService = languageService;
	}

	/**
	 *
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get() {
		logger.info("Admin: Fetching all languages");

		List<LanguageDto> languages = languageService.findAll()
				.stream()
				.map(TransformLanguage::toDtoAdmin)
				.toList();
		return ResponseEntity.ok(languages);
	}

	/**
	 * 
	 * @param dtos Languages to be saved
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> put(@RequestBody List<LanguageDto> dtos) {
		logger.info("Admin: Creating new languages");

		if ( !ListUtils.isEmpty(dtos) ) {
			List<Language> toBeSaved = dtos.stream()
					.map(TransformLanguage::fromDtoAdmin)
					.toList();
			languageService.save(toBeSaved);
		}

		List<LanguageDto> saved = languageService.findAll()
				.stream()
				.map(TransformLanguage::toDtoAdmin)
				.toList();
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