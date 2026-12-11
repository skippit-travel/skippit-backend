package com.skippit.availability;

import com.skippit.listing.SkippersListingFacade;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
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
        if (amount <= 0 || (discount != null && (discount < 0 || discount > 100))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        return skippersListingFacade.replaceAvailabilityDates(user.getId(), skipperId, startDate, endDate, amount, discount)
                .stream()
                .map(AvailabilityDateResponse::from)
                .toList();
    }

    @DeleteMapping("/dates")
    public void delete(
            @CurrentUser AuthUser user,
            @PathVariable Long skipperId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate endDate
    ) {
        skippersListingFacade.deleteAvailabilityDates(user.getId(), skipperId, startDate, endDate);
    }

    @DeleteMapping
    public void delete(@CurrentUser AuthUser user, @PathVariable Long skipperId) {
        skippersListingFacade.deleteFutureAvailabilityDates(user.getId(), skipperId);
    }
}
