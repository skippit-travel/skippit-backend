package com.skippit.rest.admin;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminRegionDto;
import com.skippit.dto.location.AdminRegionResponse;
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
@RequestMapping(value = "/api/admin/regions")
public class AdminRegionsRest {
    private final LocationService locationService;

    public AdminRegionsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public Page<AdminRegionResponse> getRegions(
            PageFilters pageFilters,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = Pageable.unpaged();
        return locationService.findAllRegions(pageable).map(AdminRegionResponse::from);
    }

    @PostMapping
    public AdminRegionResponse postRegion(@RequestBody @Valid AdminRegionDto adminRegion) {
        var country = locationService.getCountry(adminRegion.getCountry().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));

        var region = TransformLocation.fromDto(adminRegion);
        region.setCountry(country);
        region = locationService.saveRegion(region);

        return AdminRegionResponse.from(region);
    }

    @PutMapping
    public AdminRegionResponse putRegion(@RequestBody @Validated({ Default.class, AdminUpdateValidation.class }) AdminRegionDto adminRegion) {
        var location = locationService.saveRegion(TransformLocation.fromDto(adminRegion));

        return AdminRegionResponse.from(location);
    }

    @DeleteMapping("/{regionId}")
    public void deleteRegion(@PathVariable Long regionId) {
        if (locationService.hasLocationsForRegion(regionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        locationService.hardDeleteRegion(regionId);
    }
}
