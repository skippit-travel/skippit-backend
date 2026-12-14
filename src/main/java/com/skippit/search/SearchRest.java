package com.skippit.search;

import com.skippit.common.PageFilters;
import com.skippit.skipper.SkipperSearchResultResponse;
import com.skippit.skipper.SkipperService;
import com.skippit.yacht.YachtSearchResultResponse;
import com.skippit.yacht.YachtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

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
            @Valid SearchFilters searchFilters,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        return skipperService.search(searchFilters, pageFilters, sort);
    }

    @GetMapping("/yachts")
    public Page<YachtSearchResultResponse> searchYachts(
            @Valid YachtSearchFilters searchFilters,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return yachtService.search(searchFilters, pageFilters, sort, locale);
    }

    public record YachtDatesResponse(@NotNull LocalDate from, @NotNull LocalDate to) {}

    @GetMapping("/yachts/nearby")
    public List<YachtDatesResponse> nearby(@Valid YachtSearchFilters filters) {
        return yachtService.nearby(filters).stream()
                .map(trip -> new YachtDatesResponse(trip.from(), trip.checkout()))
                .toList();
    }

    @GetMapping("/sitemap")
    public SitemapResponse getSitemap() {
        return new SitemapResponse(skipperService.findPublicIds(), yachtService.findPublicIds());
    }
}
