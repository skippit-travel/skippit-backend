package com.tnt.skipper.rest.business.booking;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.service.account.business.AccountService;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/bookings")
public class BookingRest {

	private final OrderService orderService;
	private final AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param orderService OrderService
	 * @param accountService BusinessAccountService
	 */
	@Autowired
	public BookingRest(OrderService orderService, AccountService accountService) {
		this.orderService = orderService;
		this.accountService = accountService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {

		Account account = accountService.findByUser(user.getId());
		List<Order> orders = orderService.findForAccount(account.getId());

		if ( orders == null ) {
			orders = new ArrayList<>();
		}

		List<OrderDto> orderDtos = orders.stream()
				.map(TransformOrder::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(orderDtos);
	}
}
