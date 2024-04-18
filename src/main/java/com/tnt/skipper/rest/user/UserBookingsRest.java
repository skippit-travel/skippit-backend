package com.tnt.skipper.rest.user;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/bookings")
public class UserBookingsRest {

    private final OrderService orderService;

    /**
     * Constructor
     *
     * @param orderService OrderService
     */
    @Autowired
    public UserBookingsRest(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     *
     * @param user Logged in user
     * @return The response
     */
    @GetMapping
    public ResponseEntity<List<OrderDto>> get(@CurrentUser AuthUser user) {
        List<OrderDto> orders = orderService.findForUser(user.getId())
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
        Optional<Order> order = orderService.findByIdForUser(id, user.getId());
        return order.map(TransformOrder::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

