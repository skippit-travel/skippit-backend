package com.skippit.rest.search;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.skipper.SkipperSearchResultResponse;
import com.skippit.dto.product.yacht.YachtSearchResultResponse;
import com.skippit.service.product.skipper.SkipperService;
import com.skippit.service.product.yacht.YachtService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/search")
public class SearchRest {
    private final SkipperService skipperService;
    private final YachtService yachtService;

    public SearchRest(SkipperService skipperService, YachtService yachtService) {
        this.skipperService = skipperService;
        this.yachtService = yachtService;
    }

    @GetMapping("/crew")
    public Page<SkipperSearchResultResponse> searchProfiles(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return skipperService.search(searchFilters, pageFilters, sort);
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
