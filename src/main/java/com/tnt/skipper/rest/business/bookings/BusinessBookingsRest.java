package com.tnt.skipper.rest.business.bookings;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/business/bookings")
public class BusinessBookingsRest {

	private final CrewService crewService;
	private final OrderService orderService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
	 * @param orderService OrderService
	 */
	@Autowired
	public BusinessBookingsRest(CrewService crewService, OrderService orderService) {
		this.crewService = crewService;
		this.orderService = orderService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<List<OrderDto>> get(@CurrentUser AuthUser user) {
		Crew crew = crewService.findByUser(user.getId());
		List<OrderDto> orders = orderService.findForCrew(crew.getId())
            .stream()
            .map(TransformOrder::toDto)
            .toList();
		return ResponseEntity.ok(orders);
	}

    /**
     * Get an order by id for logged-in user
     *
     * @param user Logged in user
     * @param id Order id
     * @return ResponseEntity<OrderDto>
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {
        Crew crew = crewService.findByUser(user.getId());
        Optional<Order> order = orderService.findByIdForCrew(id, crew.getId());
        return order.map(TransformOrder::toDto)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Approve the booking with id
     *
     * @param user AuthUser
     * @param id Long
     * @return Void
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<OrderDto> approve(@CurrentUser AuthUser user, @PathVariable Long id) {
        if (user.isAdmin() || user.isBusiness()) {
            orderService.updateBookStatus(id, BookStatus.APPROVED);
            return get(user, id);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Reject booking with id
     *
     * @param user AuthUser
     * @param id Long
     * @return Void
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<OrderDto> reject(@CurrentUser AuthUser user, @PathVariable Long id) {
        if (user.isAdmin() || user.isBusiness()) {
            orderService.updateBookStatus(id, BookStatus.REJECTED);
            return get(user, id);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
