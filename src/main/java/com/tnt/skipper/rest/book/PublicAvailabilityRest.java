package com.tnt.skipper.rest.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.availability.ProductAvailabilityFactory;
import com.tnt.skipper.service.book.CrewBookingFacade;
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
public class PublicAvailabilityRest {

    private final CrewService crewService;
    private final CrewBookingFacade crewBookingFacade;

    /**
     * Constructor
     *
     * @param crewService       CrewService
     * @param crewBookingFacade SkipperBookingFacade
     */
    @Autowired
    public PublicAvailabilityRest(
            CrewService crewService,
            CrewBookingFacade crewBookingFacade
    ) {
        this.crewService = crewService;
        this.crewBookingFacade = crewBookingFacade;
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
    public ResponseEntity<Map<String, Object>> get(
            @PathVariable("id") Long id,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        OfferDto offer = crewBookingFacade.getOffer(id, dates);
        Map<String, Object> response = new HashMap<>();
        response.put("offer", offer);
        return ResponseEntity.ok(response);
    }
}
