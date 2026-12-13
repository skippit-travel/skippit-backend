package com.skippit.provider;

import com.skippit.common.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportRunRepository extends AbstractRepository<ImportRun> {
    Optional<ImportRun> findFirstByConnectionIdAndKindAndScopeOrderByIdDesc(Long connectionId, ImportScopeKind kind, String scope);

    Optional<ImportRun> findFirstByConnectionIdAndKindAndScopeAndOutcomeOrderByIdDesc(Long connectionId, ImportScopeKind kind, String scope, ImportOutcome outcome);

    List<ImportRun> findTop20ByConnectionIdOrderByIdDesc(Long connectionId);
}
