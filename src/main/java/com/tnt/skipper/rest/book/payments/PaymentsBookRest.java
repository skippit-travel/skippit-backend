package com.tnt.skipper.rest.book.payments;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformBusinessAccount;
import com.tnt.skipper.transform.TransformOrder;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/payments/book")
public class PaymentsBookRest {

	private OrderService orderService;
	private AvailabilityService availabilityService;
	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param orderService
	 * @param availabilityService
	 * @param businessAccountService
	 */
	@Autowired
	public PaymentsBookRest(OrderService orderService, AvailabilityService availabilityService, BusinessAccountService businessAccountService) {
		this.orderService = orderService;
		this.availabilityService = availabilityService;
		this.businessAccountService = businessAccountService;
	}

	/**
	 *
	 * @param user
	 * @param account
	 * @param from
	 * @param to
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(
			@AuthenticationPrincipal User user,
			@RequestParam("account") Long account,
			@RequestParam("from")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate from,
			@RequestParam("to")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate to
	) {

		List<LocalDate> days = DateUtils.getDateRange(from, to);
		BusinessAccount businessAccount = businessAccountService.getActiveOverviewById(account, days);
		if ( businessAccount == null ) return ResponseEntity.ok(HttpStatus.NOT_FOUND);

		Long price = businessAccountService.getBookAccountPrice(account, days);

		BusinessAccountDto dto = TransformBusinessAccount.toBookOverviewDto(businessAccount);
		dto.setEurocents(price);

		return ResponseEntity.ok(dto);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> create(@AuthenticationPrincipal User user, @RequestBody OrderDto dto) {

		List<AvailabilityItem> availabilities = availabilityService.getItemsForAccountBetweenDates(dto.getAccount().getId(), dto.getFrom(), dto.getTo());
		Long eurocents = availabilities
				.stream()
				.map(AvailabilityItem::getAvailability)
				.map(Availability::getEurocents)
				.reduce(0L, Long::sum);

		// Transform dto to entity
		Order order = TransformOrder.fromDto(dto);
		order.setBookStatus(BookStatus.PAYMENT_PENDING);
		order.setUser(user);
		order.setEurocents(eurocents);

		// Save payments
		order = orderService.save(order);

		// Send the response
		BaseModelDto response = new BaseModelDto(order.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 *
	 * @param user
	 * @param order
	 * @return
	 */
	@PutMapping
	public ResponseEntity<?> confirm(@AuthenticationPrincipal User user, @RequestBody Long order) {
		orderService.updateBookStatus(order, BookStatus.PAYMENT_CONFIRMED);

		return ResponseEntity.ok(HttpStatus.OK);
	}
}
