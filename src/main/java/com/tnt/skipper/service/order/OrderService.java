package com.tnt.skipper.service.order;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.repository.order.OrderRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.specifications.BookingsSpecs;
import com.tnt.skipper.transform.TransformOrder;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
	public Page<OrderDto> findForCrew(Long crewId, PageFilters pageFilters, String quickFilter, @Nullable String[] sort, String timezone) {
        LocalDate now = DateUtils.nowZoned(timezone);
        Specification<Order> specs = Specification.where(BookingsSpecs.forCrew(crewId));
        if ("pending".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.pendingApproval(now));
        }
        else if ("current".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.current(now));
        }
        else if ("upcoming".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.upcoming(now));
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return getRepo()
                .findAll(specs, pageable)
                .map(TransformOrder::toDto);
	}

    /**
     * Retrieves an Optional<Order> for the given orderId and crewUserId.
     *
     * @param orderId    The ID of the order to retrieve
     * @param crewUserId The ID of the crew user
     * @return Optional<Order>
     */
    public Optional<Order> findByIdAndCrewUser(Long orderId, Long crewUserId) {
        return getRepo().findByIdAndCrewUser(orderId, TransformUser.get(crewUserId));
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

    public int updateBookingStatus(Long userId, Long bookingId, BookStatus status) {
        return getRepo().updateBookingStatus(TransformUser.get(userId), bookingId, status);
    }
}
