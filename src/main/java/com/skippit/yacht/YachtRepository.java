package com.skippit.yacht;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import com.skippit.product.BookingManagerSource;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface YachtRepository extends AbstractRepository<Yacht>, QuerydslPredicateExecutor<Yacht> {
    List<Yacht> findAllByExternalSourceIdIn(List<String> ids);

    List<Yacht> findAllByExternalSourceSourceAndExternalSourceCompanyIdAndStatus(BookingManagerSource source, String companyId, Status status);

    @Query("SELECT e.id FROM #{#entityName} e WHERE e.status = :status ORDER BY e.id")
    List<Long> findIdsByStatus(@Param("status") Status status);
}
