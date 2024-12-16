package com.skippit.rest.admin;

import com.skippit.dto.RestResponse;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminLocationDto;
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
@RequestMapping(value = "${skippit.rest.admin-url}/locations")
public class AdminLocationsRest {

    private final LocationService locationService;

    /**
     * Constructor
     *
     * @param locationService LocationService
     */
    @Autowired
    public AdminLocationsRest(LocationService locationService) {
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
    public ResponseEntity<Page<AdminLocationDto>> getLocations(
            PageFilters pageFilters,
            @RequestParam(name = "locale", required = false) String localeString
    ) {
        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        Pageable pageable = Pageable.unpaged();
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return ResponseEntity.ok(locationService.findAll(pageable).map(TransformLocation::toAdminDto));
    }

    /**
     * Handles the creation of a new location.
     * Validates the user's admin status before allowing the operation.
     * Converts the provided location data transfer object into a domain model, saves it,
     * and creates a new mapping if necessary.
     *
     * @param user AuthUser - the currently authenticated user making the request
     * @param adminLocation AdminLocationDto - the location data transfer object containing location information
     * @return ResponseEntity<AdminLocationDto>
     */
    @PostMapping
    public ResponseEntity<RestResponse> postLocation(@CurrentUser AuthUser user, @RequestBody AdminLocationDto adminLocation) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
        }

        var validations = validateLocation(adminLocation, false);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var region = locationService.getRegion(adminLocation.getRegion().getId());
        if (region.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Create the location
        var location = TransformLocation.fromDto(adminLocation);
        location.setRegion(region.get());
        location = locationService.save(location);

        // Create the mapping
        if (adminLocation.getNausysLocationMapping() != null) {
            var mapping = TransformLocation.newLocationMapping(
                    location,
                    adminLocation.getNausysLocationMapping().externalLocationId(),
                    adminLocation.getNausysLocationMapping().source()
            );
            mapping = locationService.saveMapping(mapping);
            location.setNausysMapping(mapping);
        }

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    /**
     * Updates the location information and its associated location mapping based on the provided location ID.
     * If a mapping does not exist, creates a new one with the provided details.
     *
     * @param user AuthUser
     * @param locationId Long
     * @param adminLocation AdminLocationDto
     * @return ResponseEntity<AdminLocationDto>
     */
    @PutMapping("/{locationId}")
    public ResponseEntity<RestResponse> putLocation(@CurrentUser AuthUser user, @PathVariable Long locationId, @RequestBody AdminLocationDto adminLocation) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
        }

        var validations = validateLocation(adminLocation, true);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        // Update the location
        var location = locationService.save(TransformLocation.fromDto(adminLocation));

        // Update the nausys mapping
        var mappingDto = adminLocation.getNausysLocationMapping();
        var mapping = locationService.getMapping(mappingDto.source(), locationId)
                .map(m -> {
                    m.setExternalLocationId(mappingDto.externalLocationId());
                    return m;
                })
                .orElseGet(() -> TransformLocation.newLocationMapping(location, mappingDto.externalLocationId(), mappingDto.source()));
        mapping = locationService.saveMapping(mapping);
        location.setNausysMapping(mapping);

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    /**
     * Deletes a location specified by its ID. This operation is restricted to users with admin privileges.
     *
     * @param user AuthUser
     * @param locationId Long - the ID of the location to be deleted
     * @return ResponseEntity<Void>
     */
    @DeleteMapping("/{locationId}")
    public ResponseEntity<Void> deleteLocation(@CurrentUser AuthUser user, @PathVariable Long locationId) {
        if ( !RestUtils.isAdmin(user) ) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .build();
        }
        locationService.deleteMappings(locationId);
        locationService.hardDelete(locationId);
        return ResponseEntity.ok().build();
    }

    /**
     * Validates the provided admin location data and returns a collection of validation errors, if any.
     *
     * @param adminLocation AdminLocationDto
     * @param isPut indicates whether the validation is for a PUT request
     * @return ValidationsDto
     */
    private ValidationsDto validateLocation(AdminLocationDto adminLocation, boolean isPut) {
        var validations = ValidationsDto.create();
        if (isPut && adminLocation.getId() == null) {
            validations.add(new ErrorDto("location.id.null", "id is required"));
        }
        if (adminLocation.getNameTranslations() == null || !StringUtils.hasText(adminLocation.getNameTranslations().getTextEN())) {
            validations.add(new ErrorDto("location.nameTranslations.textEN.null", "nameTranslations.textEN is required"));
        }
        if (adminLocation.getRegion() == null || adminLocation.getRegion().getId() == null) {
            validations.add(new ErrorDto("location.region.id.null", "region.id is required"));
        }
        if (adminLocation.getNausysLocationMapping() != null) {
            if (adminLocation.getNausysLocationMapping().externalLocationId() == null) {
                validations.add(new ErrorDto("location.nausysLocationMapping.externalLocationId.null", "nausysLocationMapping.externalLocationId is required"));
            }
            if (adminLocation.getNausysLocationMapping().source() == null) {
                validations.add(new ErrorDto("location.nausysLocationMapping.source.null", "nausysLocationMapping.source is required"));
            }
        }
        return validations;
    }
}
