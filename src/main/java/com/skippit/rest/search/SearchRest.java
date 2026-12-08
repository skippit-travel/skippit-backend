package com.skippit.rest.search;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.crew.CrewDto;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.product.yacht.YachtService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/search")
public class SearchRest {
    private final CrewService crewService;
    private final YachtService yachtService;

    public SearchRest(CrewService crewService, YachtService yachtService) {
        this.crewService = crewService;
        this.yachtService = yachtService;
    }

    @GetMapping("/crew")
    public ResponseEntity<Page<CrewDto>> searchProfiles(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Page<CrewDto> crews = crewService.search(searchFilters, pageFilters, sort);
        return ResponseEntity.ok(crews);
    }

    @GetMapping("/yachts")
    public ResponseEntity<Page<YachtTeaserDto>> searchYachts(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Page<YachtTeaserDto> yachts = yachtService.search(searchFilters, pageFilters, sort);
        return ResponseEntity.ok(yachts);
    }
}
