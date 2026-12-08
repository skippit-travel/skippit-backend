package com.skippit.location;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/locations")
public class AdminLocationsRest {
    private final LocationService locationService;

    public AdminLocationsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<AdminLocationResponse> getLocations() {
        return locationService.findAllLocations();
    }

    @PostMapping
    public AdminLocationResponse postLocation(@RequestBody @Valid AdminLocationDto adminLocation) {
        adminLocation.setId(null);
        return locationService.createLocation(adminLocation);
    }

    @PutMapping("/{locationId}")
    public AdminLocationResponse putLocation(@PathVariable Long locationId, @RequestBody @Valid AdminLocationDto adminLocation) {
        adminLocation.setId(locationId);
        return locationService.updateLocation(locationId, adminLocation);
    }

    @DeleteMapping("/{locationId}")
    public void deleteLocation(@PathVariable Long locationId) {
        locationService.deleteLocation(locationId);
    }
}
