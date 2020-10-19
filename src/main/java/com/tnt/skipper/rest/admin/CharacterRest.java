package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.service.tag.CharacterService;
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
@RequestMapping(value = "${skipper.rest.base-url}/admin/characters")
public class CharacterRest {
	private final Logger logger = LoggerFactory.getLogger(CharacterRest.class);

	private final CharacterService characterService;
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param characterService CharacterService
	 * @param errorMessageService ErrorMessageService
	 */
	@Autowired
	public CharacterRest(CharacterService characterService, ErrorMessageService errorMessageService) {
		this.characterService = characterService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all characters");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<Character> characters = characterService.findAll();
		return new ResponseEntity<>(characters, HttpStatus.OK);
	}

	/**
	 * 
	 * @param user
	 * @param characters
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@CurrentUser AuthUser user, @RequestBody List<Character> characters) {
		logger.info("Admin: Creating new characters");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		if ( ListUtils.isEmpty(characters) ) {
			return new ResponseEntity<>(characters, HttpStatus.OK);
		}

		// Save/Update Licences
		Iterable<Character> saved = characterService.save(characters);

		// Send the response
		return new ResponseEntity<>(saved, HttpStatus.OK);
	}
}