package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExternalRefRepository extends AbstractRepository<ExternalRef> {
    Optional<ExternalRef> findByConnectionIdAndKindAndScopeAndExternalKey(Long connectionId, ExternalRefKind kind, String scope, String externalKey);

    List<ExternalRef> findAllByConnectionIdAndKindAndScope(Long connectionId, ExternalRefKind kind, String scope);

    Optional<ExternalRef> findByConnectionIdAndVesselId(Long connectionId, Long vesselId);

    List<ExternalRef> findAllByVesselIdOrderById(Long vesselId);

    List<ExternalRef> findAllByConnectionIdAndKind(Long connectionId, ExternalRefKind kind);

    Optional<ExternalRef> findFirstByConnectionIdAndKindAndBaseId(Long connectionId, ExternalRefKind kind, Long baseId);
}
