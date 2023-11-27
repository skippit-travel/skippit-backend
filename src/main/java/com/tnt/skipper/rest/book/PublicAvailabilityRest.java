package com.tnt.skipper.rest.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.ProductAvailabilityFactory;
import com.tnt.skipper.service.book.SkipperBookingFacade;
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

    private final AccountService accountService;
    private final SkipperBookingFacade skipperBookingFacade;

    /**
     * Constructor
     *
     * @param accountService       AccountService
     * @param skipperBookingFacade SkipperBookingFacade
     */
    @Autowired
    public PublicAvailabilityRest(
            AccountService accountService,
            SkipperBookingFacade skipperBookingFacade
    ) {
        this.accountService = accountService;
        this.skipperBookingFacade = skipperBookingFacade;
    }

    /**
     * Get availabilities by account
     *
     * @param id The account id
     * @return The response
     */
    @GetMapping(params = {"account"})
    public ResponseEntity<List<LocalDate>> get(@RequestParam("account") Long id) {

        Account account = accountService.getActiveById(id);
        if (account == null) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .build();
        }

        List<LocalDate> availabilityDates = ProductAvailabilityFactory.get(Product.CREW)
                .fetchAvailability(account.getId())
                .stream()
                .map(AvailabilityDate::getDate)
                .toList();

        return ResponseEntity.ok(availabilityDates);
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
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        OfferDto offer = skipperBookingFacade.getOffer(id, dates);
        Map<String, Object> response = new HashMap<>();
        response.put("offer", offer);
        return ResponseEntity.ok(response);
    }
}
