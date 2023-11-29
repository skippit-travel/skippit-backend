package com.tnt.skipper.repository.settings;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.settings.PayoutOption;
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
