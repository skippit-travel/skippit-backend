package com.skippit.reference;

import com.skippit.common.Status;
import com.skippit.location.AreaGroupResponse;
import com.skippit.location.AreaGroupService;
import com.skippit.location.AreaResponse;
import com.skippit.location.AreaService;
import com.skippit.location.CountryResponse;
import com.skippit.location.LocationService;
import com.skippit.location.LocationTeaserResponse;
import com.skippit.location.RegionResponse;
import com.skippit.skipper.CrewType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@RestController
@RequestMapping(value = "/api/commons")
public class CommonsRest {
    private final TagService tagService;
    private final AreaService areaService;
    private final LanguageService languageService;
    private final LocationService locationService;
    private final AreaGroupService areaGroupService;
    private final QualificationService qualificationService;

    public CommonsRest(
            TagService tagService,
            AreaService areaService,
            LanguageService languageService,
            LocationService locationService,
            AreaGroupService areaGroupService,
            QualificationService qualificationService
    ) {
        this.tagService = tagService;
        this.areaService = areaService;
        this.languageService = languageService;
        this.locationService = locationService;
        this.areaGroupService = areaGroupService;
        this.qualificationService = qualificationService;
    }

    @GetMapping
    public CommonsDto get(@RequestParam(defaultValue = "en") Locale locale) {
        CommonsDto commons = new CommonsDto();
        commons.setCrewTypes(Arrays.asList(CrewType.SKIPPER, CrewType.DECKHAND, CrewType.HOSTESS));
        commons.setQualifications(qualificationService.findAllByStatus(Status.ACTIVE).stream().map(QualificationResponse::from).toList());
        commons.setCountries(locationService.findAllActiveCountries(locale));
        commons.setRegions(locationService.findAllActiveRegions(locale));
        commons.setLocations(locationService.findAllActiveLocations(locale));
        commons.setLanguages(languageService.findAllByStatus(Status.ACTIVE).stream().map(LanguageResponse::from).toList());
        commons.setAreaGroups(areaGroupService.findAllByStatus(Status.ACTIVE).stream().map(AreaGroupResponse::from).toList());
        commons.setTags(tagService.findAllByStatus(Status.ACTIVE).stream().map(TagResponse::from).toList());

        return commons;
    }

    @GetMapping(value = "/crew-types")
    public List<CrewType> getCrewTypes() {
        return Arrays.asList(
                CrewType.SKIPPER,
                CrewType.DECKHAND,
                CrewType.HOSTESS
        );
    }

    @GetMapping(value = "/licences")
    public List<QualificationResponse> getLicences() {
        return qualificationService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(QualificationResponse::from)
                .toList();
    }

    @GetMapping(value = "/languages")
    public List<LanguageResponse> getLanguages() {
        return languageService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(LanguageResponse::from)
                .toList();
    }

    @GetMapping(value = "/countries")
    public List<CountryResponse> getCountries(@RequestParam(defaultValue = "en") Locale locale) {
        return locationService.findAllActiveCountries(locale);
    }

    @GetMapping(value = "/regions")
    public List<RegionResponse> getRegions(@RequestParam(defaultValue = "en") Locale locale) {
        return locationService.findAllActiveRegions(locale);
    }

    @GetMapping("/locations")
    public List<LocationTeaserResponse> getLocations(@RequestParam(defaultValue = "en") Locale locale) {
        return locationService.findAllActiveLocationTeasers(locale);
    }

    @GetMapping(value = "/area-groups")
    public List<AreaGroupResponse> getAreaGroups() {
        return areaGroupService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(AreaGroupResponse::from)
                .toList();
    }

    @GetMapping("/areas")
    public List<AreaResponse> getAreas() {
        List<AreaResponse> areas = areaService.findAllByStatus(Status.ACTIVE)
                .stream()
                .sorted((a1, a2) -> {
                    if (a1.getOrder() != null && a2.getOrder() == null) return -1;
                    if (a1.getOrder() == null && a2.getOrder() != null) return 1;
                    if (a1.getOrder() != null && a2.getOrder() != null && !Objects.equals(a1.getOrder(), a2.getOrder())) {
                        return a1.getOrder().compareTo(a2.getOrder());
                    }
                    return a1.getCode().compareTo(a2.getCode());
                })
                .map(AreaResponse::from)
                .toList();

        return areas;
    }

    @GetMapping(value = "/tags")
    public List<TagResponse> getTags() {
        return tagService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(TagResponse::from)
                .toList();
    }
}
