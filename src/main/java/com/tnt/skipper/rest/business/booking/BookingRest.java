package com.tnt.skipper.rest.business.booking;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@RequestMapping(value = "${skipper.rest.base-url}/bookings")
public class BookingRest {

	private OrderService orderService;
	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param orderService
	 * @param businessAccountService
	 */
	@Autowired
	public BookingRest(OrderService orderService, BusinessAccountService businessAccountService) {
		this.orderService = orderService;
		this.businessAccountService = businessAccountService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {

		BusinessAccount account = businessAccountService.findByUser(user.getId());
		List<Order> orders = orderService.findForAccount(account.getId());

		if ( orders == null ) {
			orders = new ArrayList<>();
		}

		return ResponseEntity.ok(orders.stream().map(TransformOrder::toDto).collect(Collectors.toList()));
	}
}
