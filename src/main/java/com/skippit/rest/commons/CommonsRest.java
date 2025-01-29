package com.skippit.rest.commons;

import com.skippit.dto.area.AreaDto;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.commons.CommonsDto;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.language.LanguageDto;
import com.skippit.dto.location.CountryDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.qualification.QualificationDto;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.CrewType;
import com.skippit.service.area.AreaGroupService;
import com.skippit.service.area.AreaService;
import com.skippit.service.general.TagService;
import com.skippit.service.language.LanguageService;
import com.skippit.service.location.CountryService;
import com.skippit.service.location.LocationService;
import com.skippit.service.qualification.QualificationService;
import com.skippit.transform.TransformLanguage;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.area.TransformArea;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.transform.general.TransformTag;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.crew.TransformQualification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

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
    private final CountryService countryService;
	private final LanguageService languageService;
    private final LocationService locationService;
	private final AreaGroupService areaGroupService;
	private final QualificationService qualificationService;

	/**
	 * Constructor
	 *
	 * @param tagService TagService
     * @param areaService AreaService
     * @param countryService CountryService
	 * @param languageService LanguageService
     * @param locationService LocationService
	 * @param areaGroupService AreaGroupService
	 * @param qualificationService QualificationService
	 */
    @Autowired
	public CommonsRest(
			TagService tagService,
			AreaService areaService,
            CountryService countryService,
			LanguageService languageService,
            LocationService locationService,
			AreaGroupService areaGroupService,
			QualificationService qualificationService
	) {
		this.tagService = tagService;
		this.areaService = areaService;
        this.countryService = countryService;
		this.languageService = languageService;
        this.locationService = locationService;
		this.areaGroupService = areaGroupService;
		this.qualificationService = qualificationService;
	}

	/**
	 *
	 * @return All commons vocabularies
	 */
	@GetMapping
	public ResponseEntity<CommonsDto> get(@RequestParam(name = "locale", required = false) String localeString) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;

		CommonsDto commons = new CommonsDto();
		commons.setCrewTypes(Arrays.asList(CrewType.SKIPPER, CrewType.DECKHAND, CrewType.HOSTESS));
		commons.setQualifications(qualificationService.findAllByStatus(Status.ACTIVE).stream().map(TransformQualification::toDtoPublic).toList());
        commons.setCountries(
            countryService
                .findAllByStatus(Status.ACTIVE)
                .stream()
                .map(country -> TransformLocation.toDto(country, locale, TransformLocation.PUBLIC_COUNTRY_OPTIONS))
                .toList()
        );
        commons.setRegions(
            locationService
                .findAllActiveRegions()
                .stream()
                .map(region -> TransformLocation.toDto(region, locale, TransformLocation.PUBLIC_REGION_OPTIONS))
                .toList()
        );
        commons.setLocations(
            locationService
                .findAllActiveLocations()
                .stream()
                .map(location -> TransformLocation.toDto(location, locale, TransformLocation.PUBLIC_LOCATION_OPTIONS))
                .toList()
        );
		commons.setLanguages(languageService.findAllByStatus(Status.ACTIVE).stream().map(TransformLanguage::toDtoPublic).toList());
		commons.setAreaGroups(areaGroupService.findAllByStatus(Status.ACTIVE).stream().map(TransformAreaGroup::toDtoPublic).toList());
		commons.setTags(tagService.findAllByStatus(Status.ACTIVE).stream().map(TransformTag::toDto).toList());

		return ResponseEntity.ok(commons);
	}

	/**
	 *
	 * @return All crew types
	 */
	@GetMapping(value = "/crew-types")
	public ResponseEntity<List<CrewType>> getCrewTypes() {
		return ResponseEntity.ok(Arrays.asList(
				CrewType.SKIPPER,
				CrewType.DECKHAND,
				CrewType.HOSTESS)
		);
	}

	/**
	 *
	 * @return All licences types
	 */
	@GetMapping(value = "/licences")
	public ResponseEntity<List<QualificationDto>> getLicences() {
		List<QualificationDto> licences = qualificationService.findAllByStatus(Status.ACTIVE)
				.stream()
				.map(TransformQualification::toDtoPublic)
				.toList();
		return ResponseEntity.ok(licences);
	}

    /**
     *
     * @return All languages
     */
    @GetMapping(value = "/languages")
    public ResponseEntity<List<LanguageDto>> getLanguages() {
        List<LanguageDto> languages = languageService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(TransformLanguage::toDtoPublic)
                .toList();
        return ResponseEntity.ok(languages);
    }

    /**
     *
     * @return All countries
     */
    @GetMapping(value = "/countries")
    public ResponseEntity<List<CountryDto>> getCountries(@RequestParam(name = "locale", required = false) String localeString) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        List<CountryDto> countries = countryService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(country -> TransformLocation.toDto(country, locale, TransformLocation.PUBLIC_COUNTRY_OPTIONS))
                .toList();
        return ResponseEntity.ok(countries);
    }

    /**
     * Retrieves the list of all active regions and transforms them into RegionDto objects.
     *
     * @return ResponseEntity<List<RegionDto>>
     */
    @GetMapping(value = "/regions")
    public ResponseEntity<List<RegionDto>> getRegions(@RequestParam(name = "locale", required = false) String localeString) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        List<RegionDto> regions = locationService.findAllActiveRegions()
                .stream()
                .map(region -> TransformLocation.toDto(region, locale, TransformLocation.PUBLIC_REGION_OPTIONS))
                .toList();
        return ResponseEntity.ok(regions);
    }

    /**
     * Retrieves a list of active location details based on the provided locale.
     *
     * @param localeString optional query parameter for specifying the locale as a string.
     *                     If not provided, the default locale will be set to English.
     * @return List<LocationDto>
     */
    @GetMapping("/locations")
    public ResponseEntity<List<LocationDto>> getLocations(@RequestParam(name = "locale", required = false) String localeString) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        List<LocationDto> locations = locationService.findAllActiveLocations()
                .stream()
                .map(location -> TransformLocation.toDto(location, locale, TransformOptions.of("id", "code", "name")))
                .toList();
        return ResponseEntity.ok(locations);
    }

	/**
	 *
	 * @return All area groups
	 */
	@GetMapping(value = "/area-groups")
	public ResponseEntity<List<AreaGroupDto>> getAreaGroups() {
		List<AreaGroupDto> areaGroups = areaGroupService.findAllByStatus(Status.ACTIVE)
				.stream()
				.map(TransformAreaGroup::toDtoPublic)
				.toList();

		return ResponseEntity.ok(areaGroups);
	}

	@GetMapping("/areas")
	public ResponseEntity<List<AreaDto>> getAreas() {
		List<AreaDto> areas = areaService.findAllByStatus(Status.ACTIVE)
				.stream()
				.sorted((a1, a2) -> {
					if (a1.getOrder() != null && a2.getOrder() == null) return -1;
					if (a1.getOrder() == null && a2.getOrder() != null) return 1;
					if (a1.getOrder() != null && a2.getOrder() != null && !Objects.equals(a1.getOrder(), a2.getOrder())) {
						return a1.getOrder().compareTo(a2.getOrder());
					}
					return a1.getCode().compareTo(a2.getCode());
				})
				.map(TransformArea::toDtoPublic)
				.toList();

		return ResponseEntity.ok(areas);
	}

	/**
	 *
	 * @return All tags
	 */
	@GetMapping(value = "/tags")
	public ResponseEntity<List<TagDto>> getTags() {
		List<TagDto> tags = tagService.findAllByStatus(Status.ACTIVE)
				.stream()
				.map(TransformTag::toDto)
				.toList();

		return ResponseEntity.ok(tags);
	}
}