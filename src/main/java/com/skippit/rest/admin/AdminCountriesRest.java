package com.skippit.rest.admin;

import com.skippit.dto.RestResponse;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminCountryDto;
import com.skippit.dto.validation.ErrorDto;
import com.skippit.dto.validation.ValidationsDto;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/admin/countries")
public class AdminCountriesRest {
    private final LocationService locationService;

    public AdminCountriesRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<Page<AdminCountryDto>> getCountries(
            PageFilters pageFilters,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = Pageable.unpaged();
        return ResponseEntity.ok(locationService.findAllCountries(pageable).map(TransformLocation::toAdminDto));
    }

    @PostMapping
    public ResponseEntity<RestResponse> postCountry(@RequestBody AdminCountryDto adminCountry) {
        var validations = validateCountry(adminCountry, false);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var country = TransformLocation.fromDto(adminCountry);
        country = locationService.saveCountry(country);

        return ResponseEntity.ok(TransformLocation.toAdminDto(country));
    }

    @PutMapping
    public ResponseEntity<RestResponse> putCountry(@RequestBody AdminCountryDto adminCountry) {
        var validations = validateCountry(adminCountry, true);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var location = locationService.saveCountry(TransformLocation.fromDto(adminCountry));

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    @DeleteMapping("/{countryId}")
    public ResponseEntity<Void> deleteCountry(@PathVariable Long countryId) {
        if (locationService.hasRegionsForCountry(countryId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(null);
        }

        locationService.hardDeleteCountry(countryId);
        return ResponseEntity.ok().build();
    }

    private ValidationsDto validateCountry(AdminCountryDto adminCountry, boolean isPut) {
        var validations = ValidationsDto.create();
        if (isPut && adminCountry.getId() == null) {
            validations.add(new ErrorDto("country.id.null", "id is required"));
        }
        if (!StringUtils.hasText(adminCountry.getIso())) {
            validations.add(new ErrorDto("country.iso.null", "iso is required"));
        }
        if (adminCountry.getNameTranslations() == null || !StringUtils.hasText(adminCountry.getNameTranslations().getTextEN())) {
            validations.add(new ErrorDto("country.nameTranslations.textEN.null", "nameTranslations.textEN is required"));
        }
        return validations;
    }
}
