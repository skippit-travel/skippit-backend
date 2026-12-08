package com.skippit.repository.product.crew;

import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CrewRepository extends AbstractRepository<Crew>, QuerydslPredicateExecutor<Crew> {

    long countByUserId(Long userId);
    long countByUserIdAndStatusNot(Long userId, Status status);

    Optional<Crew> findOneByIdAndStatus(Long id, Status status);
    Page<Crew> findAllByUserIdAndStatusNot(Long userId, Status status, Pageable pageable);
    Optional<Crew> findByIdAndUserIdAndStatusNot(Long id, Long userId, Status status);

	@Modifying
	@Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
	void updateStatus(@Param("id") Long id, @Param("status") Status status);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.status = com.skippit.model.base.Status.DELETED WHERE e.id = :id AND e.user.id = :userId")
    int markDeletedByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("UPDATE #{#entityName} e SET e.status = com.skippit.model.base.Status.DELETED WHERE e.user.id = :userId")
    int markDeletedByUserId(@Param("userId") Long userId);
}
