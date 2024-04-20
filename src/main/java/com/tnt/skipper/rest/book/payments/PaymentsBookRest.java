package com.tnt.skipper.rest.book.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tnt.skipper.dto.book.CreateSkipperBookingDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.product.crew.CrewOverviewDto;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.admin.SkippitSettingsService;
import com.tnt.skipper.service.book.CrewBookingFacade;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/payments/book")
public class PaymentsBookRest {

	private final CrewService crewService;
	private final OrderService orderService;
	private final CrewBookingFacade crewBookingFacade;
    private final SkippitSettingsService skippitSettingsService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param orderService OrderService
	 * @param crewBookingFacade CrewBookingFacade
     * @param skippitSettingsService SkippitSettingsService
	 */
	@Autowired
	public PaymentsBookRest(
			CrewService crewService,
			OrderService orderService,
			CrewBookingFacade crewBookingFacade,
            SkippitSettingsService skippitSettingsService
	) {
		this.crewService = crewService;
		this.orderService = orderService;
		this.crewBookingFacade = crewBookingFacade;
        this.skippitSettingsService = skippitSettingsService;
	}

	/**
	 *
	 * @param crewId Crew to get
	 * @param from Date from
	 * @param to Date to
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> overview(
			@RequestParam("crew") Long crewId,
			@RequestParam("from")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate from,
			@RequestParam("to")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate to
	) {

		List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
		Crew crew = crewService.getAvailableCrewForDates(crewId, dates);
		if ( crew == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

		OfferDto offer = crewBookingFacade.getOffer(crewId, dates);
		CrewOverviewDto skipperOverview = TransformCrew.toCrewOverview(crew, offer);
		return ResponseEntity.ok(skipperOverview);
	}

	/**
	 *
	 * @param authUser Logged in user
	 * @param dto Order to be created
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> create(@CurrentUser AuthUser authUser, @RequestBody @Validated CreateSkipperBookingDto dto) {

        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(dto.getFrom(), dto.getTo());
        Crew crew = crewService.getAvailableCrewForDates(dto.getCrew(), dates);
        if ( crew == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

        Order order = crewBookingFacade.createBooking(authUser, dto.getCrew(), dto.getGuests(), dates);
        if (order == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode response = mapper.createObjectNode();
        response.put("order", order.getId());
        response.put("skipPayment", skippitSettingsService.settings().getSkipPayment());
        response.put("requireApproval", crew.getAvailability().getRequireApproval());
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
	}

	/**
	 *
	 * @param order Order to be confirmed
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> confirm(@RequestBody Long order) {
		orderService.updateBookStatus(order, BookStatus.APPROVED);
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
