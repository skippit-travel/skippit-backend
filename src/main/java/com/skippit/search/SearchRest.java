package com.skippit.search;

import com.skippit.common.PageFilters;
import com.skippit.skipper.SkipperSearchResultResponse;
import com.skippit.skipper.SkipperService;
import com.skippit.yacht.YachtSearchResultResponse;
import com.skippit.yacht.YachtService;
import jakarta.validation.Valid;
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
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return skipperService.search(searchFilters, pageFilters, sort);
    }

    @GetMapping("/yachts")
    public Page<YachtSearchResultResponse> searchYachts(
            SearchFilters searchFilters,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return yachtService.search(searchFilters, pageFilters, sort);
    }

    @GetMapping("/sitemap")
    public SitemapResponse getSitemap() {
        return new SitemapResponse(skipperService.findPublicIds(), yachtService.findPublicIds());
    }
}
