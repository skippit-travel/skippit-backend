package com.skippit.rest.commons;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminLocationDto;
import com.skippit.dto.location.LocationMappingDto;
import com.skippit.model.location.LocationMapping;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/commons/locations")
public class CommonsLocationsRest {

    private final LocationService locationService;

    /**
     * Constructor
     *
     * @param locationService LocationService
     */
    @Autowired
    public CommonsLocationsRest(LocationService locationService) {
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
        return ResponseEntity.ok(locationService.findAll(pageable).map(location -> TransformLocation.toAdminDto(location, locale)));
    }

    /**
     * Updates the location information and its associated location mapping based on the provided location ID.
     * If a mapping does not exist, creates a new one with the provided details.
     *
     * @param locationId Long
     * @param location AdminLocationDto
     * @return ResponseEntity<AdminLocationDto>
     */
    @PutMapping("/{locationId}")
    public ResponseEntity<AdminLocationDto> putLocation(@PathVariable Long locationId, @RequestBody AdminLocationDto location) {
        var mappingDto = location.getNausysLocationMapping();
        var mapping = locationService.getMapping(mappingDto.source(), locationId)
                .map(m -> {
                    m.setExternalLocationId(mappingDto.externalLocationId());
                    return m;
                })
                .orElseGet(() -> {
                    var id = LocationMapping.ID.builder()
                        .locationFk(locationId)
                        .externalLocationId(mappingDto.externalLocationId())
                        .source(mappingDto.source())
                        .build();

                    return LocationMapping.builder()
                        .id(id)
                        .source(mappingDto.source())
                        .externalLocationId(mappingDto.externalLocationId())
                        .build();
                });
        mapping = locationService.saveMapping(mapping);
        location.setNausysLocationMapping(new LocationMappingDto(mapping.getExternalLocationId(), mapping.getSource()));
        return ResponseEntity.ok(location);
    }
}
