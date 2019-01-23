package com.tnt.skipper.rest.order;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/orders")
public class OrderRest {

	private OrderService orderService;

	/**
	 * Constructor
	 *
	 * @param orderService
	 */
	@Autowired
	public OrderRest(OrderService orderService) {
		this.orderService = orderService;
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody OrderDto dto) {

		// Transform dto to entity
		Order order = TransformOrder.fromDto(dto);
		order.setUser(user);

		// Save order
		order = orderService.save(order);

		// Send the response
		BaseModelDto response = new BaseModelDto(order.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
}
