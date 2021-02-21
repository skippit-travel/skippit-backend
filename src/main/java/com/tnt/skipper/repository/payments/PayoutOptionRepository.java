package com.tnt.skipper.repository.payments;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.payments.PayoutOption;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface PayoutOptionRepository extends AbstractRepository<PayoutOption> {
	Iterable<PayoutOption> findAllByUserIdAndStatus(Long id, Status status);
}
