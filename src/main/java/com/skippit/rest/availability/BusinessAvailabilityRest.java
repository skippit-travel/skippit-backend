package com.skippit.rest.availability;

import com.skippit.dto.availability.AvailabilityDateResponse;
import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.dto.availability.AvailabilityOptionsResponse;
import com.skippit.dto.availability.AvailabilityResponse;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import com.skippit.utils.ActiveTimezones;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/business/listings/skippers/{crewId}/availability")
public class BusinessAvailabilityRest {
    private final SkippersListingFacade skippersListingFacade;

    public BusinessAvailabilityRest(SkippersListingFacade skippersListingFacade) {
        this.skippersListingFacade = skippersListingFacade;
    }

    @GetMapping
    public AvailabilityResponse get(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        var availability = skippersListingFacade.getAvailability(user.getId(), crewId);
        return AvailabilityResponse.from(availability, ActiveTimezones.EUROPE_ATHENS);
    }

    @PostMapping
    public AvailabilityOptionsResponse post(@CurrentUser AuthUser user, @PathVariable Long crewId, @RequestBody AvailabilityDto dto) {
        var availability = skippersListingFacade.saveAvailabilityOptions(user.getId(), crewId, dto);
        return AvailabilityOptionsResponse.from(availability);
    }

    @PostMapping("/dates")
    public List<AvailabilityDateResponse> post(
            @CurrentUser AuthUser user,
            @PathVariable Long crewId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate endDate,
            @RequestParam Integer amount,
            @RequestParam(required = false) Integer discount
    ) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return skippersListingFacade.replaceAvailabilityDates(user.getId(), crewId, startDate, endDate, amount, discount)
                .stream()
                .map(AvailabilityDateResponse::from)
                .toList();
    }

    @DeleteMapping
    public void delete(@CurrentUser AuthUser user, @PathVariable Long crewId) {
        skippersListingFacade.deleteFutureAvailabilityDates(user.getId(), crewId);
    }
}
