package com.skippit.rest.admin;

import com.skippit.dto.RestResponse;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminCountryDto;
import com.skippit.dto.validation.ErrorDto;
import com.skippit.dto.validation.ValidationsDto;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import com.skippit.utils.RestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/countries")
public class AdminCountriesRest {

    private final LocationService locationService;

    /**
     * Constructor
     *
     * @param locationService LocationService
     */
    @Autowired
    public AdminCountriesRest(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Retrieves a paginated list of locations.
     *
     * @param pageFilters PageFilters
     * @param localeString String
     * @return ResponseEntity<Page<LocationDto>>
     */
    @GetMapping
    public ResponseEntity<Page<AdminCountryDto>> getCountries(
            PageFilters pageFilters,
            @RequestParam(name = "locale", required = false) String localeString
    ) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        Pageable pageable = Pageable.unpaged();
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return ResponseEntity.ok(locationService.findAllCountries(pageable).map(TransformLocation::toAdminDto));
    }

    /**
     * Handles the creation of a new country.
     *
     * @param user AuthUser - The authenticated user making the request, annotated with {@code @CurrentUser}.
     * @param adminCountry RestResponse - The region information provided in the request body, validated as {@code AdminCountryDto}.
     * @return ResponseEntity<AdminRegionDto>
     */
    @PostMapping
    public ResponseEntity<RestResponse> postCountry(@CurrentUser AuthUser user, @RequestBody AdminCountryDto adminCountry) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        var validations = validateCountry(adminCountry, false);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        // Create the location
        var country = TransformLocation.fromDto(adminCountry);
        country = locationService.saveCountry(country);

        return ResponseEntity.ok(TransformLocation.toAdminDto(country));
    }

    /**
     * Updates the country information for the specified location.
     *
     * @param user AuthUser - The authenticated user making the request. Must have administrative privileges.
     * @param adminCountry AdminCountryDto - The details of the region to update, provided in the request body as a validated DTO.
     * @return ResponseEntity<RestResponse>
     */
    @PutMapping
    public ResponseEntity<RestResponse> putCountry(@CurrentUser AuthUser user, @RequestBody AdminCountryDto adminCountry) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        var validations = validateCountry(adminCountry, true);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        // Update the location
        var location = locationService.saveCountry(TransformLocation.fromDto(adminCountry));

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    /**
     * Deletes a country specified by its ID. This operation is restricted to users with admin privileges.
     *
     * @param user AuthUser
     * @param countryId Long - the ID of the country to be deleted
     * @return ResponseEntity<Void>
     */
    @DeleteMapping("/{countryId}")
    public ResponseEntity<Void> deleteCountry(@CurrentUser AuthUser user, @PathVariable Long countryId) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        if (locationService.hasRegionsForCountry(countryId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(null);
        }

        locationService.hardDeleteCountry(countryId);
        return ResponseEntity.ok().build();
    }

    /**
     * Validates the country data of the provided admin region.
     *
     * @param adminCountry AdminCountryDto
     * @param isPut indicates whether the validation is for a PUT request
     * @return ValidationsDto
     */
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
