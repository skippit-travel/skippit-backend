package com.skippit.availability;

import com.skippit.booking.BookingService;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.common.DateUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/availability")
public class AvailabilityRest {
    private final BookingService bookingService;
    private final GenericAvailabilityService genericAvailabilityService;

    public AvailabilityRest(BookingService bookingService, GenericAvailabilityService genericAvailabilityService) {
        this.bookingService = bookingService;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    @GetMapping
    public List<LocalDate> get(@RequestParam("product") Long productId) {
        return genericAvailabilityService
                .fetchAvailability(productId)
                .stream()
                .map(AvailabilityDate::getDate)
                .toList();
    }

    @GetMapping(value = "/check/{id}", params = {"from", "to"})
    public AvailabilityCheckResponse get(
            @PathVariable("id") Long id,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Offer offer = bookingService.createOffer(id, dates);
        return new AvailabilityCheckResponse(OfferResponse.from(offer));
    }
}
