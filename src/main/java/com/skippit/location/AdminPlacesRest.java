package com.skippit.location;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/admin/places")
public class AdminPlacesRest {
    private final AdminGeographyService adminGeographyService;

    public AdminPlacesRest(AdminGeographyService adminGeographyService) {
        this.adminGeographyService = adminGeographyService;
    }

    @GetMapping
    public List<AdminPlaceResponse> getPlaces() {
        return adminGeographyService.findPlaces();
    }

    @PostMapping
    public AdminPlaceResponse postPlace(@RequestBody @Valid AdminPlaceDto dto) {
        return adminGeographyService.savePlace(null, dto);
    }

    @PutMapping("/{placeId}")
    public AdminPlaceResponse putPlace(@PathVariable Long placeId, @RequestBody @Valid AdminPlaceDto dto) {
        return adminGeographyService.savePlace(placeId, dto);
    }

    @DeleteMapping("/{placeId}")
    public void deletePlace(@PathVariable Long placeId) {
        adminGeographyService.deletePlace(placeId);
    }
}
