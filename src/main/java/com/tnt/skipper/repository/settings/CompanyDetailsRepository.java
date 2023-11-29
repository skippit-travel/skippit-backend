package com.tnt.skipper.repository.settings;

import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CompanyDetailsRepository extends AbstractRepository<CompanyDetails> {
    Optional<CompanyDetails> findOneByUserIdAndStatus(Long id, Status status);
    void deleteByUserId(Long userId);
}
