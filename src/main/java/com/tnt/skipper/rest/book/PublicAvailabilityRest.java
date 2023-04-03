package com.tnt.skipper.rest.book;

import com.tnt.skipper.dto.availability.AvailabilityItemDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.book.BookFacade;
import com.tnt.skipper.transform.TransformAvailabilityItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/availability")
public class PublicAvailabilityRest {

    private final BookFacade bookFacade;
    private final AccountService accountService;

    /**
     * Constructor
     *
     * @param bookFacade BookFacade
     * @param accountService AccountService
     */
    @Autowired
    public PublicAvailabilityRest(BookFacade bookFacade, AccountService accountService) {
        this.bookFacade = bookFacade;
        this.accountService = accountService;
    }

    /**
     * Get availabilities by account
     *
     * @param id The account id
     * @return The response
     */
    @GetMapping(params = {"account"})
    public ResponseEntity<Object> get(@RequestParam("account") Long id) {

        Account account = accountService.findOne(id);
        if (account == null) {
            return ResponseEntity
                    .ok()
                    .build();
        }

        List<AvailabilityItemDto> availabilityItems = account
                .getAvailabilityConfig()
                .getAvailabilities()
                .stream()
                .flatMap(availability -> availability.getItems().stream())
                .map(TransformAvailabilityItem::toDto)
                .toList();

        return ResponseEntity.ok(availabilityItems);
    }

    /**
     * Check availability and get offer for account in date range
     *
     * @param id The account id to get offer for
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
        OfferDto offer = bookFacade.getOffer(id, from, to);
        Map<String, Object> response = new HashMap<>();
        response.put("offer", offer);
        return ResponseEntity.ok(response);
    }
}
