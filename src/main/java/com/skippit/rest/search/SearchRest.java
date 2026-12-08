package com.skippit.rest.search;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.crew.CrewSearchResultResponse;
import com.skippit.dto.product.yacht.YachtSearchResultResponse;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.product.yacht.YachtService;
import org.springframework.data.domain.Page;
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
    public Page<CrewSearchResultResponse> searchProfiles(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return crewService.search(searchFilters, pageFilters, sort);
    }

    @GetMapping("/yachts")
    public Page<YachtSearchResultResponse> searchYachts(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return yachtService.search(searchFilters, pageFilters, sort);
    }
}
