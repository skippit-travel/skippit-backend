package com.tnt.skipper.rest.order;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.availability.AvailabilityService;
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

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/orders")
public class OrderRest {

	private OrderService orderService;
	private AvailabilityService availabilityService;

	/**
	 * Constructor
	 *
	 * @param orderService
	 */
	@Autowired
	public OrderRest(OrderService orderService, AvailabilityService availabilityService) {
		this.orderService = orderService;
		this.availabilityService = availabilityService;
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody OrderDto dto) {

		List<AvailabilityItem> availabilities = availabilityService.getItemsForAccountBetweenDates(dto.getAccount().getId(), dto.getFrom(), dto.getTo());

		// Transform dto to entity
		Order order = TransformOrder.fromDto(dto);
		order.setUser(user);
		order.setPrice(availabilities.get(0).getAvailability().getPrice());

		// Save order
		order = orderService.save(order);

		// Send the response
		BaseModelDto response = new BaseModelDto(order.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
}
