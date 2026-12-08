package com.skippit.rest.admin;

import com.skippit.dto.RestResponse;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminLocationDto;
import com.skippit.dto.validation.ErrorDto;
import com.skippit.dto.validation.ValidationsDto;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/admin/locations")
public class AdminLocationsRest {
    private final LocationService locationService;

    public AdminLocationsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<Page<AdminLocationDto>> getLocations(
            PageFilters pageFilters,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = Pageable.unpaged();
        return ResponseEntity.ok(locationService.findAll(pageable).map(TransformLocation::toAdminDto));
    }

    @PostMapping
    public ResponseEntity<RestResponse> postLocation(@RequestBody AdminLocationDto adminLocation) {
        var validations = validateLocation(adminLocation, false);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var region = locationService.getRegion(adminLocation.getRegion().getId());
        if (region.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        var location = TransformLocation.fromDto(adminLocation);
        location.setRegion(region.get());
        location = locationService.save(location);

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

    @PutMapping("/{locationId}")
    public ResponseEntity<RestResponse> putLocation(@PathVariable Long locationId, @RequestBody AdminLocationDto adminLocation) {
        if (!locationId.equals(adminLocation.getId())) {
            return ResponseEntity.badRequest().build();
        }
        var validations = validateLocation(adminLocation, true);
        if (validations.hasErrors()) {
            return ResponseEntity.badRequest().body(validations);
        }

        var location = locationService.save(TransformLocation.fromDto(adminLocation));

        var mappingDto = adminLocation.getNausysLocationMapping();
        if (mappingDto != null) {
            var mapping = locationService.getMapping(mappingDto.source(), locationId)
                    .map(m -> {
                        m.setExternalLocationId(mappingDto.externalLocationId());
                        return m;
                    })
                    .orElseGet(() -> TransformLocation.newLocationMapping(location, mappingDto.externalLocationId(), mappingDto.source()));
            location.setNausysMapping(locationService.saveMapping(mapping));
        }

        return ResponseEntity.ok(TransformLocation.toAdminDto(location));
    }

    @DeleteMapping("/{locationId}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long locationId) {
        locationService.deleteMappings(locationId);
        locationService.hardDelete(locationId);
        return ResponseEntity.ok().build();
    }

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
