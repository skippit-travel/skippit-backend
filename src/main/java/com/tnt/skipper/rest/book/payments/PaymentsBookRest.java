package com.tnt.skipper.rest.book.payments;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.business.profile.SkipperOverviewDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.book.BookFacade;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformAccount;
import com.tnt.skipper.transform.TransformOrder;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
@RequestMapping(value = "${skippit.rest.api-url}/payments/book")
public class PaymentsBookRest {

	private final BookFacade bookFacade;
	private final OrderService orderService;
	private final AccountService accountService;
	private final AvailabilityService availabilityService;

	/**
	 * Constructor
	 *
	 * @param bookFacade BookFacade
	 * @param orderService OrderService
	 * @param accountService BusinessAccountService
	 * @param availabilityService AvailabilityService
	 */
	@Autowired
	public PaymentsBookRest(
			BookFacade bookFacade,
			OrderService orderService,
			AccountService accountService,
			AvailabilityService availabilityService
	) {
		this.bookFacade = bookFacade;
		this.orderService = orderService;
		this.accountService = accountService;
		this.availabilityService = availabilityService;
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

		List<LocalDate> days = DateUtils.getDaysRangeExclusive(from, to);
		Account businessAccount = accountService.getActiveOverviewById(account, days);
		if ( businessAccount == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

		OfferDto offer = bookFacade.getOffer(account, from, to);
		SkipperOverviewDto skipperOverview = TransformAccount.toSkipperOverview(businessAccount, offer);

		return ResponseEntity.ok(skipperOverview);
	}

	/**
	 *
	 * @param authUser Logged in user
	 * @param dto Order to be created
	 * @return The response
	 */
	@PostMapping
	public ResponseEntity<Object> create(@CurrentUser AuthUser authUser, @RequestBody OrderDto dto) {

		List<AvailabilityItem> availabilities = availabilityService.getItemsForAccountBetweenDates(dto.getAccount().getId(), dto.getFrom(), dto.getTo());
		Long eurocents = availabilities
				.stream()
				.map(AvailabilityItem::getAvailability)
				.map(Availability::getEurocents)
				.reduce(0L, Long::sum);

		// Transform dto to entity
		User user = TransformUser.authToUser(authUser);
		Order order = TransformOrder.fromDto(dto);
		order.setBookStatus(BookStatus.PAYMENT_PENDING);
		order.setUser(user);
		order.setEurocents(eurocents);

		// Save payments
		order = orderService.save(order);

		// Send the response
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
