package com.skippit.company;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyDetailsRepository extends AbstractRepository<CompanyDetails> {
    Optional<CompanyDetails> findOneByIdAndUserId(Long companyId, Long userId);
    List<CompanyDetails> findAllByUserId(Long userId);
    List<CompanyDetails> findAllByUserIdAndStatus(Long userId, Status status);
}
