package com.skippit.location;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/regions")
public class AdminRegionsRest {
    private final LocationService locationService;

    public AdminRegionsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<AdminRegionResponse> getRegions() {
        return locationService.findAllRegions();
    }

    @PostMapping
    public AdminRegionResponse postRegion(@RequestBody @Valid AdminRegionDto adminRegion) {
        adminRegion.setId(null);
        return locationService.createRegion(adminRegion);
    }

    @PutMapping("/{regionId}")
    public AdminRegionResponse putRegion(@PathVariable Long regionId, @RequestBody @Valid AdminRegionDto adminRegion) {
        adminRegion.setId(regionId);
        return locationService.updateRegion(adminRegion);
    }

    @DeleteMapping("/{regionId}")
    public void deleteRegion(@PathVariable Long regionId) {
        if (locationService.hasLocationsForRegion(regionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        locationService.hardDeleteRegion(regionId);
    }
}
