package com.tnt.skipper.rest.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.service.book.BookFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/availability/check")
public class CheckAvailabilityRest {

    private BookFacade bookFacade;

    /**
     * Constructor
     *
     * @param bookFacade
     */
    @Autowired
    public CheckAvailabilityRest(BookFacade bookFacade) {
        this.bookFacade = bookFacade;
    }

    /**
     *
     * @param id
     * @param from
     * @param to
     * @return
     */
    @GetMapping(value = "/{id}", params = {"from", "to"})
    public ResponseEntity<?> get(
            @PathVariable("id") Long id,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        Long eurocents = bookFacade.checkAvailability(id, from, to.minusDays(1));

        Map<String, Object> response = new HashMap<>();
        response.put("offer", new OfferDto(eurocents));

        return ResponseEntity.ok(response);
    }
}
