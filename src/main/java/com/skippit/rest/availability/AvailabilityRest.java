package com.skippit.rest.availability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.service.availability.GenericAvailabilityService;
import com.skippit.service.book.BookFacade;
import com.skippit.transform.booking.TransformOffer;
import com.skippit.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/availability")
public class AvailabilityRest {

    private final BookFacade bookFacade;
    private final GenericAvailabilityService genericAvailabilityService;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Constructor
     *
     * @param bookFacade SkipperBookingFacade
     * @param genericAvailabilityService GenericAvailabilityService
     */
    @Autowired
    public AvailabilityRest(BookFacade bookFacade, GenericAvailabilityService genericAvailabilityService) {
        this.bookFacade = bookFacade;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    /**
     * Get availabilities by crew
     *
     * @param productId The crew id
     * @return The response
     */
    @GetMapping
    public ResponseEntity<List<LocalDate>> get(@RequestParam("product") Long productId) {
        List<LocalDate> availabilityDates = genericAvailabilityService
                .fetchAvailability(productId)
                .stream()
                .map(AvailabilityDate::getDate)
                .toList();
        return ResponseEntity.ok(availabilityDates);
    }

    /**
     * Check availability and get offer for crew in date range
     *
     * @param id The crew id to get offer for
     * @param from Starting date
     * @param to Ending date
     * @return The available offer
     */
    @GetMapping(value = "/check/{id}", params = {"from", "to"})
    public ResponseEntity<ObjectNode> get(
            @PathVariable("id") Long id,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Offer offer = bookFacade.createOffer(ProductType.SKIPPER, id, dates);
        ObjectNode response = mapper.createObjectNode()
                .putPOJO("offer", TransformOffer.toDto(offer));
        return ResponseEntity.ok(response);
    }
}
