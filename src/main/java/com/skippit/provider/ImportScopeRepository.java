package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportScopeRepository extends AbstractRepository<ImportScope> {
    Optional<ImportScope> findByConnectionIdAndKindAndScope(Long connectionId, ImportScopeKind kind, String scope);

    List<ImportScope> findAllByConnectionIdOrderByKindAscScopeAsc(Long connectionId);

    List<ImportScope> findAllByConnectionIdAndKind(Long connectionId, ImportScopeKind kind);
}
