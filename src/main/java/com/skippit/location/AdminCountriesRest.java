package com.skippit.location;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/countries")
public class AdminCountriesRest {
    private final LocationService locationService;

    public AdminCountriesRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<AdminCountryResponse> getCountries() {
        return locationService.findAllCountries();
    }

    @PostMapping
    public AdminCountryResponse postCountry(@RequestBody @Valid AdminCountryDto adminCountry) {
        adminCountry.setId(null);
        var country = TransformLocation.fromDto(adminCountry);
        country = locationService.saveCountry(country);

        return AdminCountryResponse.from(country);
    }

    @PutMapping("/{countryId}")
    public AdminCountryResponse putCountry(@PathVariable Long countryId, @RequestBody @Valid AdminCountryDto adminCountry) {
        adminCountry.setId(countryId);
        var country = locationService.updateCountry(TransformLocation.fromDto(adminCountry));

        return AdminCountryResponse.from(country);
    }

    @DeleteMapping("/{countryId}")
    public void deleteCountry(@PathVariable Long countryId) {
        if (locationService.hasRegionsForCountry(countryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        locationService.hardDeleteCountry(countryId);
    }
}
