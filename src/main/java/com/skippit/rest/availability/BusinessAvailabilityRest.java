package com.skippit.rest.availability;

import com.skippit.dto.availability.AvailabilityDateResponse;
import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.dto.availability.AvailabilityOptionsResponse;
import com.skippit.dto.availability.AvailabilityResponse;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.listing.SkippersListingFacade;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/business/listings/skippers/{skipperId}/availability")
public class BusinessAvailabilityRest {
    private final SkippersListingFacade skippersListingFacade;

    public BusinessAvailabilityRest(SkippersListingFacade skippersListingFacade) {
        this.skippersListingFacade = skippersListingFacade;
    }

    @GetMapping
    public AvailabilityResponse get(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        return skippersListingFacade.getAvailability(user.getId(), skipperId);
    }

    @PostMapping
    public AvailabilityOptionsResponse post(@CurrentUser AuthUser user, @PathVariable Long skipperId, @RequestBody AvailabilityDto dto) {
        var availability = skippersListingFacade.saveAvailabilityOptions(user.getId(), skipperId, dto);
        return AvailabilityOptionsResponse.from(availability);
    }

    @PostMapping("/dates")
    public List<AvailabilityDateResponse> post(
            @CurrentUser AuthUser user,
            @PathVariable Long skipperId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate endDate,
            @RequestParam Integer amount,
            @RequestParam(required = false) Integer discount
    ) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return skippersListingFacade.replaceAvailabilityDates(user.getId(), skipperId, startDate, endDate, amount, discount)
                .stream()
                .map(AvailabilityDateResponse::from)
                .toList();
    }

    @DeleteMapping
    public void delete(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        skippersListingFacade.deleteFutureAvailabilityDates(user.getId(), skipperId);
    }
}
