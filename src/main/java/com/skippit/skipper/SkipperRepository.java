package com.skippit.skipper;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkipperRepository extends AbstractRepository<Skipper>, QuerydslPredicateExecutor<Skipper> {
    long countByUserId(Long userId);
    long countByUserIdAndStatusNot(Long userId, Status status);

    Optional<Skipper> findOneByIdAndStatus(Long id, Status status);
    Page<Skipper> findAllByUserIdAndStatusNot(Long userId, Status status, Pageable pageable);
    Optional<Skipper> findByIdAndUserIdAndStatusNot(Long id, Long userId, Status status);

    // Not @Lock: its query joins skp_crew to skp_product, and can return a status older than the lock
    @Query(value = "SELECT id FROM skp_product WHERE id = :id FOR UPDATE", nativeQuery = true)
    Long lockById(@Param("id") Long id);

    @Query("SELECT e.id FROM #{#entityName} e WHERE e.status = :status ORDER BY e.id")
    List<Long> findIdsByStatus(@Param("status") Status status);

    @Modifying
    @Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
    void updateStatus(@Param("id") Long id, @Param("status") Status status);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.status = com.skippit.common.Status.DELETED WHERE e.id = :id AND e.user.id = :userId")
    int markDeletedByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.status = com.skippit.common.Status.DELETED WHERE e.user.id = :userId")
    int markDeletedByUserId(@Param("userId") Long userId);
}
