package com.skippit.yacht;

import com.skippit.common.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.skipper.SkipperSearchResultResponse;
import com.skippit.skipper.SkipperService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/product/yachts")
public class YachtRest {
    private final YachtService yachtService;
    private final SkipperService skipperService;

    public YachtRest(YachtService yachtService, SkipperService skipperService) {
        this.yachtService = yachtService;
        this.skipperService = skipperService;
    }

    @GetMapping("/{id}")
    public YachtDetailsResponse get(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Integer guests,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        return yachtService.findDetails(id, from, to, guests, locale)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/calendar")
    public YachtCalendarResponse calendar(
            @PathVariable Long id,
            @RequestParam String departure,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from
    ) {
        return yachtService.calendar(id, departure, from);
    }

    @GetMapping("/{id}/skippers")
    public Page<SkipperSearchResultResponse> skippers(
            @CurrentUser AuthUser user,
            @PathVariable Long id,
            @RequestParam String departure,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam Integer guests,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "price:ASC") String[] sort
    ) {
        return skipperService.findForYachtTrip(user, id, departure, from, to, guests, pageFilters, sort);
    }
}
