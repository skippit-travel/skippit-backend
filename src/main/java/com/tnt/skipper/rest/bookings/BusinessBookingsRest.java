package com.tnt.skipper.rest.bookings;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.transform.TransformOrder;
import com.tnt.skipper.utils.RestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
	public BusinessBookingsRest(
            CrewService crewService,
            OrderService orderService
    ) {
		this.crewService = crewService;
		this.orderService = orderService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Page<OrderDto>> get(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            String quickFilter,
            @RequestParam(defaultValue = "insertedAt:DESC") String[] sort,
            @RequestHeader(value = "Timezone", required = false) String timezone
    ) {
        if (!RestUtils.isBusiness(user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Crew crew = crewService.findByUser(user.getId());
		Page<OrderDto> orders = orderService.findForCrew(crew.getId(), pageFilters, quickFilter, sort, timezone);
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
}
