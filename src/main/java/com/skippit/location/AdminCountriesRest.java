package com.skippit.location;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/countries")
public class AdminCountriesRest {
    private final AdminGeographyService adminGeographyService;

    public AdminCountriesRest(AdminGeographyService adminGeographyService) {
        this.adminGeographyService = adminGeographyService;
    }

    @GetMapping
    public List<AdminCountryResponse> getCountries() {
        return adminGeographyService.findCountries();
    }

    @PostMapping
    public AdminCountryResponse postCountry(@RequestBody @Valid AdminCountryDto dto) {
        return adminGeographyService.saveCountry(null, dto);
    }

    @PutMapping("/{countryId}")
    public AdminCountryResponse putCountry(@PathVariable Long countryId, @RequestBody @Valid AdminCountryDto dto) {
        return adminGeographyService.saveCountry(countryId, dto);
    }

    @DeleteMapping("/{countryId}")
    public void deleteCountry(@PathVariable Long countryId) {
        adminGeographyService.deleteCountry(countryId);
    }
}
