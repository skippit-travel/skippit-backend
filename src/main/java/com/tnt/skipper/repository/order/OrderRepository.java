package com.tnt.skipper.repository.order;

import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface OrderRepository extends AbstractRepository<Order> {
    List<Order> findAllByUserId(Long userId);
    List<Order> findAllByCrewId(Long crewId);
    Optional<Order> findOneByIdAndCrewId(Long id, Long crewId);
    Optional<Order> findOneByIdAndUserId(Long id, Long userId);

    @Modifying
    @Query("UPDATE #{#entityName} set bookStatus = :status WHERE id = :id ")
    void updateBookStatus(@Param("id") Long id, @Param("status") BookStatus status);
}
