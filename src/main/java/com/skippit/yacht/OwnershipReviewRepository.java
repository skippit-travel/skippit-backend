package com.skippit.yacht;

import com.skippit.common.AbstractRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface OwnershipReviewRepository extends AbstractRepository<OwnershipReview> {
    List<OwnershipReview> findAllByOwnerIdOrderByIdDesc(Long ownerId);

    List<OwnershipReview> findAllByStateInOrderBySubmittedAtAscIdAsc(Collection<ReviewState> states);

    Optional<OwnershipReview> findByIdAndOwnerId(Long id, Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM OwnershipReview r WHERE r.id = :id")
    Optional<OwnershipReview> findLockedById(@Param("id") Long id);

    @Query("SELECT r FROM OwnershipReview r WHERE r.yacht.id = :yachtId AND r.kind = :kind AND r.state IN (com.skippit.yacht.ReviewState.DRAFT, com.skippit.yacht.ReviewState.PENDING, com.skippit.yacht.ReviewState.REJECTED)")
    Optional<OwnershipReview> findOpen(@Param("yachtId") Long yachtId, @Param("kind") ReviewKind kind);

    Optional<OwnershipReview> findFirstByYachtIdAndKindOrderByIdDesc(Long yachtId, ReviewKind kind);

    List<OwnershipReview> findAllByYachtIdAndKindAndStateIn(Long yachtId, ReviewKind kind, Collection<ReviewState> states);

    Optional<OwnershipReview> findFirstByOwnerIdAndYachtIdAndKindAndStateInOrderByIdDesc(Long ownerId, Long yachtId, ReviewKind kind, Collection<ReviewState> states);
}
