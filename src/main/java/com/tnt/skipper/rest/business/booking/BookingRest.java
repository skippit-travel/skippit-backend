package com.tnt.skipper.rest.business.booking;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/bookings")
public class BookingRest {

	private final CrewService crewService;
	private final OrderService orderService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param orderService OrderService
	 */
	@Autowired
	public BookingRest(CrewService crewService, OrderService orderService) {
		this.crewService = crewService;
		this.orderService = orderService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {

		Crew crew = crewService.findByUser(user.getId());
		List<Order> orders = orderService.findForCrew(crew.getId());

		if ( orders == null ) {
			orders = new ArrayList<>();
		}

		List<OrderDto> orderDtos = orders.stream()
				.map(TransformOrder::toDto)
				.toList();

		return ResponseEntity.ok(orderDtos);
	}
}
