package com.skippit.repository.settings;

import com.skippit.model.base.Status;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CompanyDetailsRepository extends AbstractRepository<CompanyDetails> {
    Optional<CompanyDetails> findOneByIdAndUserId(Long companyId, Long userId);
    List<CompanyDetails> findAllByUserId(Long userId);
    List<CompanyDetails> findAllByUserIdAndStatus(Long userId, Status status);
}
