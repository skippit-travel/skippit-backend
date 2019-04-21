package com.tnt.skipper.repository.order;

import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface OrderRepository extends AbstractRepository<Order> {
    List<Order> findAllByAccountId(Long account);
}
