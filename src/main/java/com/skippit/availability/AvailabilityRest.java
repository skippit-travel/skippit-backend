package com.skippit.availability;

import com.skippit.booking.BookingService;
import com.skippit.booking.Offer;
import com.skippit.booking.OfferResponse;
import com.skippit.product.ProductService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/availability")
public class AvailabilityRest {
    private final BookingService bookingService;
    private final GenericAvailabilityService genericAvailabilityService;
    private final ProductService productService;

    public AvailabilityRest(
            BookingService bookingService,
            GenericAvailabilityService genericAvailabilityService,
            ProductService productService
    ) {
        this.bookingService = bookingService;
        this.genericAvailabilityService = genericAvailabilityService;
        this.productService = productService;
    }

    @GetMapping
    public List<LocalDate> get(@RequestParam("product") Long productId) {
        productService.requireCrew(productId);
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
        productService.requireCrew(id);
        Offer offer = bookingService.createOffer(id, from, to);
        return new AvailabilityCheckResponse(OfferResponse.from(offer));
    }
}
