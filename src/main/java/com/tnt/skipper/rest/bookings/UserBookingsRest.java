package com.tnt.skipper.rest.bookings;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.service.order.OrderService;
import com.tnt.skipper.transform.TransformOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/user/bookings")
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
}

