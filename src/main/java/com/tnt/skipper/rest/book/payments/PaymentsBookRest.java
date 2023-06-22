package com.tnt.skipper.rest.book.payments;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.book.CreateSkipperBookingDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.business.profile.SkipperOverviewDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.book.SkipperBookingFacade;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformProfile;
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

	private final SkipperBookingFacade skipperBookingFacade;
	private final OrderService orderService;
	private final AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param skipperBookingFacade BookFacade
	 * @param orderService OrderService
	 * @param accountService BusinessAccountService
	 */
	@Autowired
	public PaymentsBookRest(
			SkipperBookingFacade skipperBookingFacade,
			OrderService orderService,
			AccountService accountService
	) {
		this.skipperBookingFacade = skipperBookingFacade;
		this.orderService = orderService;
		this.accountService = accountService;
	}

	/**
	 *
	 * @param account Account to get
	 * @param from Date from
	 * @param to Date to
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> overview(
			@RequestParam("account") Long account,
			@RequestParam("from")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate from,
			@RequestParam("to")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate to
	) {

		List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
		Account businessAccount = accountService.getAvailableAccountForDates(account, dates);
		if ( businessAccount == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

		OfferDto offer = skipperBookingFacade.getOffer(account, dates);
		SkipperOverviewDto skipperOverview = TransformProfile.toSkipperOverview(businessAccount, offer);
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
        Account businessAccount = accountService.getAvailableAccountForDates(dto.getAccount(), dates);
        if ( businessAccount == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

        Order order = skipperBookingFacade.createBooking(authUser, dto.getAccount(), dates);
        if (order == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .build();
        }

		BaseModelDto response = new BaseModelDto(order.getId());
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
		orderService.updateBookStatus(order, BookStatus.PAYMENT_CONFIRMED);
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
