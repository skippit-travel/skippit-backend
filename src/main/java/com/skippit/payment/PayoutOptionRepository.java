package com.skippit.payment;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PayoutOptionRepository extends AbstractRepository<PayoutOption> {
    Iterable<PayoutOption> findAllByUserIdAndStatus(Long id, Status status);

    Optional<PayoutOption> findFirstByUserIdAndStatusOrderByIdDesc(Long userId, Status status);

    Optional<PayoutOption> findByIdAndUserId(Long id, Long userId);
}
