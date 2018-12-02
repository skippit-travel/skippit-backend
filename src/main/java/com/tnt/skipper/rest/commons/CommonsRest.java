package com.tnt.skipper.rest.commons;

import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.location.WorkingAreaService;
import com.tnt.skipper.service.tag.CharacterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/commons")
public class CommonsRest {

	private LicenceService licenceService;
	private LanguageService languageService;
	private CharacterService characterService;
	private WorkingAreaService workingAreaService;

	public CommonsRest(
			LicenceService licenceService,
			LanguageService languageService,
			CharacterService characterService,
			WorkingAreaService workingAreaService) {
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.characterService = characterService;
		this.workingAreaService = workingAreaService;
	}

	@GetMapping(value = "/licences")
	public ResponseEntity<?> getLicences() {
		List<Licence> licences = licenceService.findAll();
		return new ResponseEntity<>(licences, HttpStatus.OK);
	}

	@GetMapping(value = "/languages")
	public ResponseEntity<?> getLanguages() {
		List<Language> languages = languageService.findAll();
		return new ResponseEntity<>(languages, HttpStatus.OK);
	}

	@GetMapping(value = "/characters")
	public ResponseEntity<?> getCharacters() {
		List<Character> characters = characterService.findAll();
		return new ResponseEntity<>(characters, HttpStatus.OK);
	}

	@GetMapping(value = "working-areas")
	public ResponseEntity<?> getWorkingAreas() {
		List<WorkingArea> workingAreas = workingAreaService.findAll();
		return new ResponseEntity<>(workingAreas, HttpStatus.OK);
	}
}
