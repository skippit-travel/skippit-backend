package com.tnt.skipper.service.order;

import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.repository.order.OrderRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service
public class OrderService extends AbstractService<Order, OrderRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.payments.OrderService";

	/**
	 * Constructor
	 *
	 * @param repo OrderRepository
	 */
	@Autowired
	public OrderService(OrderRepository repo) {
		super(repo);
	}

	/**
	 *
	 * @param crewId Long
	 * @return List<Order>
	 */
	public List<Order> findForCrew(Long crewId) {
		return getRepo().findAllByCrewId(crewId);
	}

    public Optional<Order> findByIdForUser(Long id, Long userId) {
        return getRepo().findOneByIdAndUserId(id, userId);
    }

	public void updateBookStatus(Long id, BookStatus status) {
		getRepo().updateBookStatus(id, status);
	}
}
