package com.skippit.repository.settings;

import com.skippit.model.base.Status;
import com.skippit.model.settings.PayoutOption;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PayoutOptionRepository extends AbstractRepository<PayoutOption> {
    Iterable<PayoutOption> findAllByUserIdAndStatus(Long id, Status status);

    Optional<PayoutOption> findByIdAndUserId(Long id, Long userId);
}
