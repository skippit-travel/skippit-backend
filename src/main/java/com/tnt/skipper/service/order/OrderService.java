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
     * Find all orders for a user
     *
     * @param userId Long
     * @return List<Order>
     */
    public List<Order> findForUser(Long userId) {
        return getRepo().findAllByUserId(userId);
    }

	/**
	 * Find all orders for a crew
	 * @param crewId Long
	 * @return List<Order>
	 */
	public List<Order> findForCrew(Long crewId) {
		return getRepo().findAllByCrewId(crewId);
	}

    /**
     * Find an order by id for a user
     *
     * @param id Long
     * @param userId Long
     * @return ptional<Order>
     */
    public Optional<Order> findByIdForUser(Long id, Long userId) {
        return getRepo().findOneByIdAndUserId(id, userId);
    }

    /**
     * Find an order by id for a crew
     *
     * @param id Long
     * @param crewId Long
     * @return ptional<Order>
     */
    public Optional<Order> findByIdForCrew(Long id, Long crewId) {
        return getRepo().findOneByIdAndCrewId(id, crewId);
    }

	public void updateBookStatus(Long id, BookStatus status) {
		getRepo().updateBookStatus(id, status);
	}
}
