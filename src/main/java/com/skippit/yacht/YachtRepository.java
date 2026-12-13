package com.skippit.yacht;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface YachtRepository extends AbstractRepository<Yacht>, QuerydslPredicateExecutor<Yacht> {
    Optional<Yacht> findByVesselIdAndCurrentTrue(Long vesselId);

    List<Yacht> findAllByVesselId(Long vesselId);

    List<Yacht> findAllByUserIdAndManagerAndCurrentTrueAndStatusNotOrderByIdDesc(Long userId, ListingManager manager, Status status);

    @Query("SELECT e.vessel.id FROM #{#entityName} e WHERE e.id = :id")
    Optional<Long> findVesselId(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM #{#entityName} e JOIN e.vessel v JOIN v.model m JOIN m.category c WHERE e.status = :status AND e.current = true AND e.review IS NULL")
    List<YachtCategory> findPublishedCategories(@Param("status") Status status);

    @Query("SELECT e.id FROM #{#entityName} e WHERE e.status = :status AND e.current = true AND e.review IS NULL ORDER BY e.id")
    List<Long> findPublishedIds(@Param("status") Status status);
}
