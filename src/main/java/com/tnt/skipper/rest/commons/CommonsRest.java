package com.tnt.skipper.rest.commons;

import com.tnt.skipper.dto.account.business.BusinessAccountTypeDto;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.commons.CommonsDto;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.service.tag.CharacterService;
import com.tnt.skipper.transform.TransformAreaGroup;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/commons")
public class CommonsRest {

	private final LicenceService licenceService;
	private final LanguageService languageService;
	private final CharacterService characterService;
	private final AreaGroupService areaGroupService;

	/**
	 * Constructor
	 *
	 * @param licenceService LicenceService
	 * @param languageService LanguageService
	 * @param characterService CharacterService
	 * @param areaGroupService AreaGroupService
	 */
	public CommonsRest(
			LicenceService licenceService,
			LanguageService languageService,
			CharacterService characterService,
			AreaGroupService areaGroupService
	) {
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.characterService = characterService;
		this.areaGroupService = areaGroupService;
	}

	/**
	 *
	 * @return All commons vocabularies
	 */
	@GetMapping
	public ResponseEntity<CommonsDto> get() {
		List<BusinessAccountTypeDto> types = Stream.of(BusinessAccountType.SKIPPER, BusinessAccountType.DECKHAND, BusinessAccountType.HOSTESS)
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

	/**
	 *
	 * @return All account types
	 */
	@GetMapping(value = "/business-account-types")
	public ResponseEntity<List<BusinessAccountTypeDto>> getBusinessAccountTypes() {
		List<BusinessAccountTypeDto> types = Stream.of(BusinessAccountType.SKIPPER, BusinessAccountType.DECKHAND, BusinessAccountType.HOSTESS)
				.map(BusinessAccountTypeDto::new)
				.collect(Collectors.toList());
		return ResponseEntity.ok(types);
	}

	/**
	 *
	 * @return All licences types
	 */
	@GetMapping(value = "/licences")
	public ResponseEntity<List<Licence>> getLicences() {
		List<Licence> licences = licenceService.findAll();
		return ResponseEntity.ok(licences);
	}

	/**
	 *
	 * @return All languages
	 */
	@GetMapping(value = "/languages")
	public ResponseEntity<List<Language>> getLanguages() {
		List<Language> languages = languageService.findAll();
		return ResponseEntity.ok(languages);
	}

	/**
	 *
	 * @return All area groups
	 */
	@GetMapping(value = "/area-groups")
	public ResponseEntity<List<AreaGroupDto>> getAreaGroups() {
		List<AreaGroupDto> areaGroups = areaGroupService.findAll()
				.stream()
				.map(TransformAreaGroup::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(areaGroups);
	}
}