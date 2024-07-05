package com.tnt.skipper.rest.availability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.book.Offer;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.service.availability.ProductAvailabilityFactory;
import com.tnt.skipper.service.book.CrewBookFacade;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.booking.TransformOffer;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/availability")
public class AvailabilityRest {

    private final CrewService crewService;
    private final CrewBookFacade crewBookFacade;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Constructor
     *
     * @param crewService    CrewService
     * @param crewBookFacade SkipperBookingFacade
     */
    @Autowired
    public AvailabilityRest(CrewService crewService, CrewBookFacade crewBookFacade) {
        this.crewService = crewService;
        this.crewBookFacade = crewBookFacade;
    }

    /**
     * Get availabilities by crew
     *
     * @param id The crew id
     * @return The response
     */
    @GetMapping(params = {"crew"})
    public ResponseEntity<List<LocalDate>> get(@RequestParam("crew") Long id) {

        Crew crew = crewService.getActiveById(id);
        if (crew == null) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .build();
        }

        List<LocalDate> availabilityDates = ProductAvailabilityFactory.get(Product.CREW)
                .fetchAvailability(crew.getId())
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
        Offer offer = crewBookFacade.createOffer(id, dates);
        ObjectNode response = mapper.createObjectNode()
                .putPOJO("offer", TransformOffer.toDto(offer));
        return ResponseEntity.ok(response);
    }
}
