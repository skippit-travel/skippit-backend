package com.skippit.reference;

import com.skippit.common.Status;
import com.skippit.location.CountryResponse;
import com.skippit.location.GeographyService;
import com.skippit.skipper.CrewType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/commons")
public class CommonsRest {
    private final TagService tagService;
    private final LanguageService languageService;
    private final GeographyService geographyService;
    private final QualificationService qualificationService;

    public CommonsRest(
            TagService tagService,
            LanguageService languageService,
            GeographyService geographyService,
            QualificationService qualificationService
    ) {
        this.tagService = tagService;
        this.languageService = languageService;
        this.geographyService = geographyService;
        this.qualificationService = qualificationService;
    }

    @GetMapping
    public CommonsDto get(@RequestParam(defaultValue = "en") Locale locale) {
        CommonsDto commons = new CommonsDto();
        commons.setCrewTypes(Arrays.asList(CrewType.SKIPPER, CrewType.DECKHAND, CrewType.HOSTESS));
        commons.setQualifications(qualificationService.findAllByStatus(Status.ACTIVE).stream().map(QualificationResponse::from).toList());
        commons.setCountries(geographyService.findAddressCountries(locale));
        commons.setLanguages(languageService.findAllByStatus(Status.ACTIVE).stream().map(LanguageResponse::from).toList());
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
        return geographyService.findAddressCountries(locale);
    }

    @GetMapping(value = "/tags")
    public List<TagResponse> getTags() {
        return tagService.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(TagResponse::from)
                .toList();
    }
}
