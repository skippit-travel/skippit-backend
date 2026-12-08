package com.skippit.rest.admin;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminLocationDto;
import com.skippit.dto.location.AdminLocationResponse;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@RestController
@RequestMapping(value = "/api/admin/locations")
public class AdminLocationsRest {
    private final LocationService locationService;

    public AdminLocationsRest(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public Page<AdminLocationResponse> getLocations(
            PageFilters pageFilters,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = Pageable.unpaged();
        return locationService.findAll(pageable).map(AdminLocationResponse::from);
    }

    @PostMapping
    public AdminLocationResponse postLocation(@RequestBody @Valid AdminLocationDto adminLocation) {
        var location = locationService.createLocation(adminLocation);
        return AdminLocationResponse.from(location);
    }

    @PutMapping("/{locationId}")
    public AdminLocationResponse putLocation(@PathVariable Long locationId, @RequestBody @Valid AdminLocationDto adminLocation) {
        if (!locationId.equals(adminLocation.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        var location = locationService.updateLocation(locationId, adminLocation);
        return AdminLocationResponse.from(location);
    }

    @DeleteMapping("/{locationId}")
    public void deleteLocation(@PathVariable Long locationId) {
        locationService.deleteLocation(locationId);
    }
}
