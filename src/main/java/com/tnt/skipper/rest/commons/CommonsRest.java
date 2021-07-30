package com.tnt.skipper.rest.commons;

import com.tnt.skipper.dto.area.AreaDto;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.commons.CommonsDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.language.LanguageDto;
import com.tnt.skipper.dto.licence.LicenceDto;
import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.area.AreaService;
import com.tnt.skipper.service.general.TagService;
import com.tnt.skipper.service.language.LanguageService;
import com.tnt.skipper.service.licence.LicenceService;
import com.tnt.skipper.transform.TransformArea;
import com.tnt.skipper.transform.TransformAreaGroup;
import com.tnt.skipper.transform.TransformLanguage;
import com.tnt.skipper.transform.TransformLicence;
import com.tnt.skipper.transform.general.TransformTag;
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
@RequestMapping(value = "${skippit.rest.api-url}/commons")
public class CommonsRest {

	private final TagService tagService;
	private final AreaService areaService;
	private final LicenceService licenceService;
	private final LanguageService languageService;
	private final AreaGroupService areaGroupService;

	/**
	 * Constructor
	 *
	 * @param tagService TagService
	 * @param licenceService LicenceService
	 * @param languageService LanguageService
	 * @param areaGroupService AreaGroupService
	 */
	public CommonsRest(
			TagService tagService,
			AreaService areaService,
			LicenceService licenceService,
			LanguageService languageService,
			AreaGroupService areaGroupService
	) {
		this.tagService = tagService;
		this.areaService = areaService;
		this.licenceService = licenceService;
		this.languageService = languageService;
		this.areaGroupService = areaGroupService;
	}

	/**
	 *
	 * @return All commons vocabularies
	 */
	@GetMapping
	public ResponseEntity<CommonsDto> get() {
		CommonsDto commons = new CommonsDto();
		commons.setBusinessAccountTypes(Arrays.asList(AccountType.SKIPPER, AccountType.DECKHAND, AccountType.HOSTESS));
		commons.setLicences(licenceService.findAll().stream().map(TransformLicence::toDtoPublic).collect(Collectors.toList()));
		commons.setLanguages(languageService.findAll().stream().map(TransformLanguage::toDtoPublic).collect(Collectors.toList()));
		commons.setAreaGroups(areaGroupService.findAll().stream().map(TransformAreaGroup::toDtoPublic).collect(Collectors.toList()));
		commons.setTags(tagService.findAll().stream().map(TransformTag::toDto).collect(Collectors.toList()));

		return ResponseEntity.ok(commons);
	}

	/**
	 *
	 * @return All account types
	 */
	@GetMapping(value = "/business-account-types")
	public ResponseEntity<List<AccountType>> getBusinessAccountTypes() {
		return ResponseEntity.ok(Arrays.asList(
				AccountType.SKIPPER,
				AccountType.DECKHAND,
				AccountType.HOSTESS)
		);
	}

	/**
	 *
	 * @return All licences types
	 */
	@GetMapping(value = "/licences")
	public ResponseEntity<List<LicenceDto>> getLicences() {
		List<LicenceDto> licences = licenceService.findAll()
				.stream()
				.map(TransformLicence::toDtoPublic)
				.collect(Collectors.toList());
		return ResponseEntity.ok(licences);
	}

	/**
	 *
	 * @return All languages
	 */
	@GetMapping(value = "/languages")
	public ResponseEntity<List<LanguageDto>> getLanguages() {
		List<LanguageDto> languages = languageService.findAll()
				.stream()
				.map(TransformLanguage::toDtoPublic)
				.collect(Collectors.toList());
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
				.map(TransformAreaGroup::toDtoPublic)
				.collect(Collectors.toList());

		return ResponseEntity.ok(areaGroups);
	}

	@GetMapping("/areas")
	public ResponseEntity<List<AreaDto>> getAreas() {
		List<AreaDto> areas = areaService.findAllByStatus(Status.ACTIVE)
				.stream()
				.map(TransformArea::toDtoPublic)
				.collect(Collectors.toList());

		return ResponseEntity.ok(areas);
	}

	/**
	 *
	 * @return All tags
	 */
	@GetMapping(value = "/tags")
	public ResponseEntity<List<TagDto>> getTags() {
		List<TagDto> tags = tagService.findAll()
				.stream()
				.map(TransformTag::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(tags);
	}
}