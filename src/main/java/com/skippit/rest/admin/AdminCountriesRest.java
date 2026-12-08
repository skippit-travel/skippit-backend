package com.skippit.rest.admin;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminCountryDto;
import com.skippit.dto.location.AdminCountryResponse;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import com.skippit.validation.groups.admin.AdminUpdateValidation;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/admin/countries")
public class AdminCountriesRest {
    private final LocationService locationService;

    public AdminCountriesRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public Page<AdminCountryResponse> getCountries(
            PageFilters pageFilters,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = Pageable.unpaged();
        return locationService.findAllCountries(pageable).map(AdminCountryResponse::from);
    }

    @PostMapping
    public AdminCountryResponse postCountry(@RequestBody @Valid AdminCountryDto adminCountry) {
        var country = TransformLocation.fromDto(adminCountry);
        country = locationService.saveCountry(country);

        return AdminCountryResponse.from(country);
    }

    @PutMapping
    public AdminCountryResponse putCountry(@RequestBody @Validated({ Default.class, AdminUpdateValidation.class }) AdminCountryDto adminCountry) {
        var location = locationService.saveCountry(TransformLocation.fromDto(adminCountry));

        return AdminCountryResponse.from(location);
    }

    @DeleteMapping("/{countryId}")
    public void deleteCountry(@PathVariable Long countryId) {
        if (locationService.hasRegionsForCountry(countryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        locationService.hardDeleteCountry(countryId);
    }
}
