package com.tnt.skipper.rest.commons;

import com.tnt.skipper.dto.account.business.BusinessAccountTypeDto;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.commons.CommonsDto;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.tag.CharacterService;
import com.tnt.skipper.transform.TransformAreaGroup;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
	private AreaGroupService areaGroupService;

	/**
	 * Constructor
	 *
	 * @param licenceService
	 * @param languageService
	 * @param characterService
	 * @param areaGroupService
	 */
	public CommonsRest(
			LicenceService licenceService,
			LanguageService languageService,
			CharacterService characterService,
			AreaGroupService areaGroupService) {
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.characterService = characterService;
		this.areaGroupService = areaGroupService;
	}

	@GetMapping
	public ResponseEntity<?> get() {
		List<BusinessAccountTypeDto> types = Arrays.asList(BusinessAccountType.SKIPPER, BusinessAccountType.DECKHAND, BusinessAccountType.HOSTESS)
				.stream()
				.map(BusinessAccountTypeDto::new)
				.collect(Collectors.toList());

		CommonsDto commons = new CommonsDto();
		commons.setBusinessAccountTypes(types);
		commons.setLicences(licenceService.findAll());
		commons.setLanguages(languageService.findAll());
		commons.setCharacters(characterService.findAll());
		commons.setAreaGroups(areaGroupService.findAll().stream().map(TransformAreaGroup::toDto).collect(Collectors.toList()));

		return ResponseEntity.ok(commons);
	}

	@GetMapping(value = "/business-account-types")
	public ResponseEntity<?> getBusinessAccountTypes() {
		List<BusinessAccountTypeDto> types = Arrays.asList(BusinessAccountType.SKIPPER, BusinessAccountType.DECKHAND, BusinessAccountType.HOSTESS)
				.stream()
				.map(BusinessAccountTypeDto::new)
				.collect(Collectors.toList());
		return ResponseEntity.ok(types);
	}

	@GetMapping(value = "/licences")
	public ResponseEntity<?> getLicences() {
		List<Licence> licences = licenceService.findAll();
		return ResponseEntity.ok(licences);
	}

	@GetMapping(value = "/languages")
	public ResponseEntity<?> getLanguages() {
		List<Language> languages = languageService.findAll();
		return ResponseEntity.ok(languages);
	}

	@GetMapping(value = "/characters")
	public ResponseEntity<?> getCharacters() {
		List<Character> characters = characterService.findAll();
		return ResponseEntity.ok(characters);
	}

	@GetMapping(value = "/area-groups")
	public ResponseEntity<?> getAreaGroups() {
		List<AreaGroupDto> areaGroups = areaGroupService.findAll()
				.stream()
				.map(TransformAreaGroup::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(areaGroups);
	}
}