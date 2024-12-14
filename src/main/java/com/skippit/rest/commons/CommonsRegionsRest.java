package com.skippit.rest.commons;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.AdminRegionDto;
import com.skippit.service.location.LocationService;
import com.skippit.transform.location.TransformLocation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/commons/regions")
public class CommonsRegionsRest {

    private final LocationService locationService;

    /**
     * Constructor
     *
     * @param locationService LocationService
     */
    @Autowired
    public CommonsRegionsRest(LocationService locationService) {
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
}
