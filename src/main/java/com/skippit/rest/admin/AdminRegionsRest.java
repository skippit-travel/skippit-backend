package com.skippit.rest.admin;

import com.skippit.dto.RestResponse;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminRegionDto;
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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/regions")
public class AdminRegionsRest {

    private final LocationService locationService;

    /**
     * Constructor
     *
     * @param locationService LocationService
     */
    @Autowired
    public AdminRegionsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Retrieves a paginated list of locations.
     *
     * @param pageFilters PageFilters
     * @param localeString String
     * @return ResponseEntity<Page<AdminRegionDto>>
     */
    @GetMapping
    public ResponseEntity<Page<AdminRegionDto>> getRegions(
            PageFilters pageFilters,
            @RequestParam(name = "locale", required = false) String localeString
    ) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        Pageable pageable = Pageable.unpaged();
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return ResponseEntity.ok(locationService.findAllRegions(pageable).map(TransformLocation::toAdminDto));
    }

    /**
     * Handles the creation of a new region location.
     *
     * @param user AuthUser - The authenticated user making the request, annotated with {@code @CurrentUser}.
     * @param adminRegion AdminRegionDto - The region information provided in the request body, validated as {@code AdminRegionDto}.
     * @return ResponseEntity<RestResponse>
     */
    @PostMapping
    public ResponseEntity<RestResponse> postRegion(@CurrentUser AuthUser user, @RequestBody AdminRegionDto adminRegion) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        var validations = validateRegion(adminRegion, false);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var country = locationService.getCountry(adminRegion.getCountry().getId());
        if (country.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Create the location
        var region = TransformLocation.fromDto(adminRegion);
        region.setCountry(country.get());
        region = locationService.saveRegion(region);

        return ResponseEntity.ok(TransformLocation.toAdminDto(region));
    }

    /**
     * Updates the region information for the specified location.
     *
     * @param user AuthUser - The authenticated user making the request. Must have administrative privileges.
     * @param adminRegion AdminRegionDto - The details of the region to update, provided in the request body as a validated DTO.
     * @return ResponseEntity<RestResponse>
     */
    @PutMapping
    public ResponseEntity<RestResponse> putRegion(@CurrentUser AuthUser user, @RequestBody @Validated AdminRegionDto adminRegion) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        var validations = validateRegion(adminRegion, true);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        // Update the location
        var location = locationService.saveRegion(TransformLocation.fromDto(adminRegion));

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    /**
     * Deletes a region specified by its ID. This operation is restricted to users with admin privileges.
     *
     * @param user AuthUser
     * @param regionId Long - the ID of the region to be deleted
     * @return ResponseEntity<Void>
     */
    @DeleteMapping("/{regionId}")
    public ResponseEntity<Void> deleteRegion(@CurrentUser AuthUser user, @PathVariable Long regionId) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        if (locationService.hasLocationsForRegion(regionId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(null);
        }

        locationService.hardDeleteRegion(regionId);
        return ResponseEntity.ok().build();
    }

    /**
     * Validates the region data of the provided admin region.
     *
     * @param adminRegion AdminRegionDto
     * @param isPut indicates whether the validation is for a PUT request
     * @return ValidationsDto
     */
    private ValidationsDto validateRegion(AdminRegionDto adminRegion, boolean isPut) {
        var validations = ValidationsDto.create();
        if (isPut && adminRegion.getId() == null) {
            validations.add(new ErrorDto("region.id.null", "id is required"));
        }
        if (adminRegion.getNameTranslations() == null || !StringUtils.hasText(adminRegion.getNameTranslations().getTextEN())) {
            validations.add(new ErrorDto("region.nameTranslations.textEN.null", "nameTranslations.textEN is required"));
        }
        if (adminRegion.getCountry() == null || adminRegion.getCountry().getId() == null) {
            validations.add(new ErrorDto("region.country.id.null", "country.id is required"));
        }
        return validations;
    }
}
