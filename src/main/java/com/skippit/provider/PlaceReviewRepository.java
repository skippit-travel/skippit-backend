package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import com.skippit.common.Status;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceReviewRepository extends AbstractRepository<PlaceReview> {
    Optional<PlaceReview> findByConnectionIdAndKindAndExternalKey(Long connectionId, ExternalRefKind kind, String externalKey);

    List<PlaceReview> findAllByStatusOrderById(Status status);

    List<PlaceReview> findAllByOrderByStatusAscIdAsc();

    long countByConnectionIdAndStatus(Long connectionId, Status status);
}
